#!/usr/bin/env bash
set -Eeuo pipefail
[[ $EUID == 0 ]] || { echo "Run with sudo."; exit 1; }
base=/var/www/bettertimetable
release="mobile-dee91c7-$(date -u +%Y%m%d%H%M%S)"
url=https://raw.githubusercontent.com/Leiou1939/BetterTimetable/dee91c765e5222369840ecd39581f182b924ca37/website
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
curl -fSL --retry 2 --connect-timeout 15 "$url/index.html" -o "$work/index.html"
curl -fSL --retry 2 --connect-timeout 15 "$url/logo.svg" -o "$work/logo.svg"
(cd "$work"; printf '%s\n' 'f0bcc6af8cc603783186a6052c79719a2ff4ca7a2915af4a735b85b3416c0e70  index.html' 'b1a2afa3fb7a36f725c4a23e20684fc00400aa568cc7ddb1d879fc5938f9ed82  logo.svg' | sha256sum -c -)
test -L "$base/current"
curl -fsSI https://bettertimetable.top/downloads/timetable-1.7.8.apk
install -d -m 0755 "$base/releases/$release" "$base/staging"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/releases/$release/"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/staging/"
curl -fsS http://127.0.0.1:8080/ -o "$work/staging.html"
cmp "$work/index.html" "$work/staging.html"
old=$(readlink "$base/current")
ln -s "releases/$release" "$base/.current.$release"
mv -Tf "$base/.current.$release" "$base/current"
if ! curl -fsS https://bettertimetable.top/ -o "$work/online.html" || ! cmp "$work/index.html" "$work/online.html"; then
  ln -s "$old" "$base/.rollback.$release"
  mv -Tf "$base/.rollback.$release" "$base/current"
  echo "Online verification failed; previous site restored." >&2
  exit 1
fi
echo "SUCCESS: responsive mobile layout published; APK mirror preserved."
