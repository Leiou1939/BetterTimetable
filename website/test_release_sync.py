import importlib.util, pathlib, tempfile, unittest, json, hashlib, io, types, os
from unittest.mock import patch
P=pathlib.Path(__file__).parent
spec=importlib.util.spec_from_file_location('worker',P/'release-sync.py')
w=importlib.util.module_from_spec(spec);spec.loader.exec_module(w)
apk=b'F'*100001
hash_=hashlib.sha256(apk).hexdigest()
def release(tag='v1.8.0', **kwargs):
    n='timetable-'+tag[1:]+'.apk'
    r=dict(tag_name=tag,draft=False,prerelease=False,published_at='2026-12-30T00:00:00Z',body='<script>bad</script> __BT_SHA__\r\n\r\nWindows-style release notes\r\n',assets=[dict(name=n,state='uploaded',browser_download_url=f'https://github.com/{w.REPO}/releases/download/{tag}/{n}',size=len(apk),digest='sha256:'+hash_)])
    r.update(kwargs);return r
class Tests(unittest.TestCase):
    def test_render(self):
        r=w.release_asset(release());r.update(minSdk=28)
        h=w.render((P/'index.html').read_text(),r)
        self.assertIn('Android 9.0 及以上',h)
        self.assertNotIn('Android 8.0 及以上',h)
        self.assertIn('&lt;script&gt;bad&lt;/script&gt;',h)
        self.assertIn('/downloads/timetable-1.8.0.apk',h)
        self.assertIn(hash_,h)
    def test_bad_release(self):
        for kwargs in [{'draft':True},{'prerelease':True},{'published_at':None}]:
            with self.assertRaises(ValueError):w.release_asset(release(**kwargs))
        r=release();r['assets'][0]['digest']=None
        with self.assertRaises(ValueError):w.release_asset(r)
    def test_sync(self):
        with tempfile.TemporaryDirectory() as td:
            b=pathlib.Path(td);m=b/'managed';d=b/'downloads';c=b/'config';m.mkdir();d.mkdir();c.mkdir()
            (m/'releases'/'v1.7.8').mkdir(parents=True)
            (m/'current').symlink_to('releases/v1.7.8')
            (m/'current'/'release.json').write_text(json.dumps(dict(tag='v1.7.8',code=1708)))
            (c/'trust.json').write_text(json.dumps(dict(package='com.liangyuchen.timetable')))
            (c/'template.html').write_text((P/'index.html').read_text())
            (c/'logo.svg').write_text('<svg/>')
            def get(url):return io.BytesIO(json.dumps(release()).encode() if url==w.API else apk)
            info=dict(signers=['old'],package='com.liangyuchen.timetable',name='1.8.0',code=1800,minSdk=28)
            with patch.multiple(w,MANAGED=m,DOWNLOADS=d,CONFIG=c,get=get,inspect_apk=lambda p:info,MIN_FREE=0):
                with self.assertRaisesRegex(ValueError,'pinned production'):w.sync()
                self.assertFalse((d/'timetable-1.8.0.apk').exists())
                info['signers']=[w.PRODUCTION_SIGNER]
                w.sync(check=True)
                self.assertEqual(os.readlink(m/'current'),'releases/v1.7.8')
                def curl(args,**kw):
                    if '-o' in args:
                        pathlib.Path(args[args.index('-o')+1]).write_bytes(apk)
                        return types.SimpleNamespace(stdout=b'')
                    return types.SimpleNamespace(stdout=b'wrong')
                with patch.object(w.subprocess,'run',curl):
                    with self.assertRaisesRegex(ValueError,'Published HTML'):w.sync()
                self.assertEqual(os.readlink(m/'current'),'releases/v1.7.8')
                def goodcurl(args,**kw):
                    if '-o' in args:
                        pathlib.Path(args[args.index('-o')+1]).write_bytes(apk)
                        return types.SimpleNamespace(stdout=b'')
                    return types.SimpleNamespace(stdout=(m/'current'/('release.json' if args[-1].endswith('/release.json') else 'index.html')).read_bytes())
                with patch.object(w.subprocess,'run',goodcurl):w.sync();w.sync()
                self.assertEqual(json.loads((m/'current'/'release.json').read_text())['tag'],'v1.8.0')
                # CRLF survives exact-byte publishing; changing it must still be rejected.
                html_path=m/'current'/'index.html'
                original=html_path.read_bytes()
                self.assertIn(b'\r\n',original)
                html_path.write_bytes(original.replace(b'\r\n',b'\n'))
                with self.assertRaisesRegex(ValueError,'Current release files differ'):w.sync()
                html_path.write_bytes(original)
                manifest_path=m/'current'/'release.json'
                original_manifest=manifest_path.read_bytes()
                manifest_path.write_bytes(original_manifest+b' ')
                with self.assertRaisesRegex(ValueError,'Current release files differ'):w.sync()
                manifest_path.write_bytes(original_manifest)
                w.sync()
                with patch.object(w,'get',lambda url:io.BytesIO(json.dumps(release('v1.7.8')).encode())):
                    with self.assertRaisesRegex(ValueError,'downgrade'):w.sync()
if __name__=='__main__':unittest.main()
