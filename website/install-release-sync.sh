#!/usr/bin/env bash
set -Eeuo pipefail
[[ $EUID == 0 ]] || { echo 'Run as root'; exit 1; }
base=/var/www/bettertimetable
config=/opt/bt-release-sync
worker=bt-sync
apk=timetable-1.7.8.apk
url=https://raw.githubusercontent.com/Leiou1939/BetterTimetable/7c189440b0da289b158671c64a4966c0c2722217/website/release-sync.py
test -L "$base/current"
test ! -e "$base/managed"
test ! -e "$config"
if getent passwd "$worker" >/dev/null; then echo 'Service user already exists; manual review needed'; exit 1; fi
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
# Pin the audited current website and APK before establishing trust.
(cd "$base"; printf '%s\n' 'f0bcc6af8cc603783186a6052c79719a2ff4ca7a2915af4a735b85b3416c0e70  current/index.html' 'b1a2afa3fb7a36f725c4a23e20684fc00400aa568cc7ddb1d879fc5938f9ed82  current/logo.svg' 'ecacaa3009125d26f90dce49e519672bc74e60aed6c241cadbef33a219ea3fba  downloads/timetable-1.7.8.apk' | sha256sum -c -)
curl -fSL --retry 2 --connect-timeout 15 "$url" -o "$work/worker.py"
(cd "$work"; echo '4525817649339fa4fbf4444fd0116038a9214d422255037f40e7358067c6ccc9  worker.py' | sha256sum -c -)
apt-get update
DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends apksigner aapt
python3 "$work/worker.py" --inspect "$base/downloads/$apk" > "$work/trust.json"
python3 - "$work/trust.json" <<'PY'
import json, sys
a=json.load(open(sys.argv[1]))
assert a['name']=='1.7.8' and a['code']>0 and a['signers'], 'Baseline APK metadata unexpected'
print('Trusted APK package:',a['package'],'versionCode:',a['code'])
PY
useradd --system --home-dir /nonexistent --shell /usr/sbin/nologin "$worker"
install -d -m 0755 "$config"
install -m 0644 "$work/worker.py" "$config/worker.py"
install -m 0644 "$base/current/index.html" "$config/template.html"
install -m 0644 "$base/current/logo.svg" "$config/logo.svg"
install -m 0644 "$work/trust.json" "$config/trust.json"
install -d -o "$worker" -g "$worker" -m 0755 "$base/managed" "$base/managed/releases"
install -d -m 0755 "$base/managed/releases/v1.7.8"
install -m 0644 "$base/current/index.html" "$base/current/logo.svg" "$base/managed/releases/v1.7.8/"
python3 - "$work/trust.json" "$base/managed/releases/v1.7.8/release.json" <<'PY'
import json, sys
info=json.load(open(sys.argv[1]))
info.update(tag='v1.7.8',filename='timetable-1.7.8.apk',url='https://github.com/Leiou1939/BetterTimetable/releases/download/v1.7.8/timetable-1.7.8.apk',sha256='ecacaa3009125d26f90dce49e519672bc74e60aed6c241cadbef33a219ea3fba',size=10430582)
with open(sys.argv[2],'w') as f: json.dump(info,f)
PY
ln -s releases/v1.7.8 "$base/managed/current"
# The service has access only to the managed website and APK output; no sudo or shell.
chown "$worker:$worker" "$base/downloads"
chmod 0755 "$base/downloads"
cat >/etc/systemd/system/bt-release-sync.service <<'UNIT'
[Unit]
Description=BetterTimetable verified release synchronization
Wants=network-online.target
After=network-online.target

[Service]
Type=oneshot
User=bt-sync
Group=bt-sync
ExecStart=/usr/bin/python3 /opt/bt-release-sync/worker.py
UMask=0022
NoNewPrivileges=true
PrivateTmp=true
PrivateDevices=true
ProtectSystem=strict
ProtectHome=true
ProtectKernelTunables=true
ProtectKernelModules=true
ProtectControlGroups=true
RestrictSUIDSGID=true
RestrictAddressFamilies=AF_UNIX AF_INET AF_INET6
ReadWritePaths=/var/www/bettertimetable/managed /var/www/bettertimetable/downloads
TimeoutStartSec=240
UNIT
cat >/etc/systemd/system/bt-release-sync.timer <<'UNIT'
[Unit]
Description=Check GitHub for stable BetterTimetable releases

[Timer]
OnBootSec=2min
OnUnitInactiveSec=5min
AccuracySec=15s
Unit=bt-release-sync.service

[Install]
WantedBy=timers.target
UNIT
systemctl daemon-reload
# Network/API/digest preflight: do not expose a new version or switch site on failure.
runuser -u "$worker" -- /usr/bin/python3 "$config/worker.py" --check
old=$(readlink "$base/current")
printf '%s\n' "$old" > "$config/previous-current.txt"
ln -s managed/current "$base/.current-sync-install"
mv -Tf "$base/.current-sync-install" "$base/current"
if ! curl -fsS --max-time 20 https://bettertimetable.top/ -o "$work/online.html" || ! cmp "$config/template.html" "$work/online.html"; then
  ln -s "$old" "$base/.current-sync-rollback"
  mv -Tf "$base/.current-sync-rollback" "$base/current"
  echo 'Baseline validation failed: previous site restored' >&2; exit 1
fi
systemctl enable --now bt-release-sync.timer
systemctl start bt-release-sync.service
systemctl list-timers --all --no-pager | grep bt-release-sync
echo 'SUCCESS: verified release synchronization enabled'
