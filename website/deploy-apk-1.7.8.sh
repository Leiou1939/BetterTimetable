#!/usr/bin/env bash
set -Eeuo pipefail
[[ $EUID == 0 ]] || { echo "Run with sudo."; exit 1; }
base=/var/www/bettertimetable
release="v1.7.8-mirror-$(date -u +%Y%m%d%H%M%S)"
site=https://raw.githubusercontent.com/Leiou1939/BetterTimetable/c3df774e2fb6f1c6e15a2109f24d7bf011be8475/website
apk=timetable-1.7.8.apk
apk_url=https://github.com/Leiou1939/BetterTimetable/releases/download/v1.7.8/timetable-1.7.8.apk
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
curl -fSL --retry 2 --connect-timeout 15 "$apk_url" -o "$work/$apk"
curl -fSL --retry 2 --connect-timeout 15 "$site/index.html" -o "$work/index.html"
curl -fSL --retry 2 --connect-timeout 15 "$site/logo.svg" -o "$work/logo.svg"
(cd "$work"; printf '%s\n' 'ecacaa3009125d26f90dce49e519672bc74e60aed6c241cadbef33a219ea3fba  timetable-1.7.8.apk' 'b9fa924b5823cd9e48c48395870b438e5434031e31e161d1936f2fa8313604f3  index.html' 'b1a2afa3fb7a36f725c4a23e20684fc00400aa568cc7ddb1d879fc5938f9ed82  logo.svg' | sha256sum -c -)
test -L "$base/current"
install -d -m 0755 "$base/releases/$release" "$base/staging" "$base/downloads"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/releases/$release/"
install -m 0644 "$work/$apk" "$base/releases/$release/$apk"
mv -f "$base/releases/$release/$apk" "$base/downloads/$apk"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/staging/"
curl -fsS http://127.0.0.1:8080/ -o "$work/staging.html"
cmp "$work/index.html" "$work/staging.html"
# Ensure the APK is downloadable before switching the official site's links.
curl -fsS "https://bettertimetable.top/downloads/$apk" -o "$work/downloaded.apk"
cmp "$work/$apk" "$work/downloaded.apk"
old=$(readlink "$base/current")
ln -s "releases/$release" "$base/.current.$release"
mv -Tf "$base/.current.$release" "$base/current"
if ! curl -fsS https://bettertimetable.top/ -o "$work/online.html" || ! cmp "$work/index.html" "$work/online.html"; then
   ln -s "$old" "$base/.rollback.$release"
   mv -Tf "$base/.rollback.$release" "$base/current"
   echo "Online page check failed; previous site restored." >&2
   exit 1
fi
curl -fsSI "https://bettertimetable.top/downloads/$apk"
curl -fsS -H 'Range: bytes=0-1023' -D - -o /dev/null "https://bettertimetable.top/downloads/$apk"
echo "SUCCESS: Official website and verified APK mirror published."
