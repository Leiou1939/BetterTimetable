#!/usr/bin/env python3
"""Publish verified stable BetterTimetable APK releases. No inbound service."""
import hashlib, json, os, re, shutil, subprocess, sys, tempfile, urllib.request
from pathlib import Path
from urllib.parse import urlsplit
from html import escape

BASE = Path('/var/www/bettertimetable')
MANAGED = BASE / 'managed'
DOWNLOADS = BASE / 'downloads'
CONFIG = Path('/opt/bt-release-sync')
REPO = 'Leiou1939/BetterTimetable'
API = f'https://api.github.com/repos/{REPO}/releases/latest'
MAX_APK = 200 * 1024 * 1024
MIN_FREE = 512 * 1024 * 1024
HEADERS = {'User-Agent': 'BetterTimetable-release-sync/1.0', 'Accept': 'application/vnd.github+json'}
TRUSTED_HOSTS = {'api.github.com','github.com','release-assets.githubusercontent.com','objects.githubusercontent.com','github-releases.githubusercontent.com'}

def version(tag):
    m = re.fullmatch(r'v(0|[1-9][0-9]{0,5})\.(0|[1-9][0-9]{0,5})\.(0|[1-9][0-9]{0,5})', tag)
    if not m: raise ValueError('Not a stable vX.Y.Z version: '+repr(tag))
    return tuple(map(int,m.groups()))

def require_url(url):
    u = urlsplit(url)
    if u.scheme != 'https' or u.hostname not in TRUSTED_HOSTS or u.username or u.password or u.port not in (None,443):
        raise ValueError('Unexpected download origin')
    return url

class Redirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        require_url(newurl)
        return super().redirect_request(req,fp,code,msg,headers,newurl)

OPENER=urllib.request.build_opener(Redirect())
def get(url):
    return OPENER.open(urllib.request.Request(require_url(url),headers=HEADERS),timeout=30)

def sha(path):
    h=hashlib.sha256()
    with path.open('rb') as f:
        for data in iter(lambda:f.read(1024*1024), b''): h.update(data)
    return h.hexdigest()

def inspect_apk(path):
    r=subprocess.run(['/usr/bin/apksigner','verify','--print-certs',str(path)],check=True,text=True,capture_output=True,timeout=90)
    signers=sorted(re.findall(r'^Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]{64})$',r.stdout,re.M))
    if not signers: raise ValueError('No verified certificate fingerprint')
    r=subprocess.run(['/usr/bin/aapt','dump','badging',str(path)],check=True,text=True,capture_output=True,timeout=45)
    m=re.search(r"^package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'",r.stdout,re.M)
    if not m: raise ValueError('APK package/version not found')
    return {'signers':[s.lower() for s in signers], 'package':m[1], 'code':int(m[2]), 'name':m[3]}

def release_asset(data):
    if data.get('draft') or data.get('prerelease'): raise ValueError('Not a stable published release')
    tag=data['tag_name']; version(tag)
    filename='timetable-'+tag[1:]+'.apk'
    assets=[a for a in data['assets'] if a.get('name')==filename and a.get('state')=='uploaded']
    if len(assets)!=1: raise ValueError('Expected exactly one uploaded APK: '+filename)
    a=assets[0]
    url=f'https://github.com/{REPO}/releases/download/{tag}/{filename}'
    if a.get('browser_download_url')!=url: raise ValueError('Unexpected release download URL')
    digest=a.get('digest') or ''
    if not re.fullmatch(r'sha256:[0-9a-fA-F]{64}',digest): raise ValueError('No trusted GitHub SHA-256 digest; retaining current release')
    size=a['size']
    if type(size) is not int or not 1 <= size <= MAX_APK: raise ValueError('Unexpected APK size')
    return {'tag':tag,'filename':filename,'url':url,'sha256':digest[7:].lower(),'size':size}

def render(template, meta):
    # Template is a root-owned copy of the audited v1.7.8 HTML.
    pairs = [
        ('v1.7.8 已发布',escape(meta['tag'])+' 已发布',1),
        ('/downloads/timetable-1.7.8.apk','/downloads/'+escape(meta['filename'],quote=True),2),
        (f'https://github.com/{REPO}/releases/download/v1.7.8/timetable-1.7.8.apk',escape(meta['url'],quote=True),2),
        ('<span>9.95 MB</span>',f'<span>{meta["size"]/1048576:.2f} MB</span>',1),
    ]
    # Replace simultaneously: GitHub links contain no '/downloads/' local prefix.
    for old,new,n in pairs:
        if template.count(old)!=n: raise ValueError('Template markers changed: '+old)
        template=template.replace(old,new)
    return template

def atomic_current(target):
    tmp=MANAGED/('.current-'+str(os.getpid()))
    tmp.symlink_to(target)
    os.replace(tmp,MANAGED/'current')

def sync(check=False):
    current=json.loads((MANAGED/'current'/'release.json').read_text())
    trust=json.loads((CONFIG/'trust.json').read_text())
    with get(API) as resp:
        raw=resp.read(2*1024*1024+1)
        if len(raw)>2*1024*1024: raise ValueError('Oversized API response')
    meta=release_asset(json.loads(raw))
    if version(meta['tag']) < version(current['tag']): raise ValueError('Refusing version downgrade')
    if meta['tag']==current['tag']:
        if meta['sha256']!=current['sha256'] or meta['size']!=current['size'] or sha(DOWNLOADS/meta['filename'])!=meta['sha256']:
            raise ValueError('Same-version artifact changed or local mirror corrupted; manual review required')
        print('Already current, hash verified:',meta['tag']); return
    html=render((CONFIG/'template.html').read_text(),meta)
    if shutil.disk_usage(DOWNLOADS).free < meta['size']+MIN_FREE: raise ValueError('Insufficient free space')
    with tempfile.TemporaryDirectory(prefix='.verify-',dir=DOWNLOADS) as td:
        apk=Path(td)/meta['filename']
        with get(meta['url']) as resp, apk.open('xb') as out:
            n=0
            while True:
                chunk=resp.read(1024*1024)
                if not chunk: break
                n+=len(chunk)
                if n>meta['size']: raise ValueError('Download exceeds declared size')
                out.write(chunk)
        if apk.stat().st_size != meta['size'] or sha(apk)!=meta['sha256']: raise ValueError('Size/hash mismatch')
        info=inspect_apk(apk)
        if info['signers']!=trust['signers'] or info['package']!=trust['package']: raise ValueError('Signing certificate/package does not match pinned trusted APK')
        if info['name']!=meta['tag'][1:] or info['code']<=current['code']: raise ValueError('APK version mismatch or non-increasing versionCode')
        meta.update(info)
        if check:
            print('Validated new release without publishing:',meta['tag']); return
        final=DOWNLOADS/meta['filename']
        if final.exists():
            if sha(final)!=meta['sha256']: raise ValueError('Existing file conflict')
        else:
            apk.chmod(0o644); os.link(apk,final)
        target=MANAGED/'releases'/meta['tag']
        if target.exists():
            if (target/'index.html').read_text()!=html or json.loads((target/'release.json').read_text())!=meta or sha(target/'logo.svg')!=sha(CONFIG/'logo.svg'):
                raise ValueError('Existing release directory conflicts; retaining current release')
        else:
            with tempfile.TemporaryDirectory(prefix='.stage-',dir=MANAGED/'releases') as tmp:
                stage=Path(tmp)/'site'; stage.mkdir(mode=0o755)
                (stage/'index.html').write_text(html)
                shutil.copyfile(CONFIG/'logo.svg',stage/'logo.svg')
                (stage/'release.json').write_text(json.dumps(meta,ensure_ascii=False)+'\n')
                stage.rename(target)
        # Verify existing web server serves the newly mirrored APK before switching.
        # Local HTTPS by hostname avoids redirect and certificate bypass.
        with tempfile.TemporaryDirectory(prefix='.http-',dir=DOWNLOADS) as td:
            checkfile=Path(td)/'check.apk'
            subprocess.run(['/usr/bin/curl','-fsS','--max-time','60','-o',str(checkfile),'https://bettertimetable.top/downloads/'+meta['filename']],check=True)
            if sha(checkfile)!=meta['sha256']: raise ValueError('Published APK differs from verified bytes')
        previous=os.readlink(MANAGED/'current')
        atomic_current('releases/'+meta['tag'])
        try:
            p=subprocess.run(['/usr/bin/curl','-fsS','--max-time','20','https://bettertimetable.top/'],check=True,capture_output=True)
            if p.stdout != html.encode(): raise ValueError('Published HTML differs from validated bytes')
        except Exception:
            atomic_current(previous)
            raise
        print('Published verified release:',meta['tag'])

if __name__=='__main__':
    if len(sys.argv)==3 and sys.argv[1]=='--inspect':
        print(json.dumps(inspect_apk(Path(sys.argv[2]))))
    else:
        sync('--check' in sys.argv)
