#!/usr/bin/env bash
# Deploy the exact reviewed static site from GitHub.
set -Eeuo pipefail
[[ $EUID == 0 ]] || { echo "Run with sudo."; exit 1; }
if ! command -v nginx >/dev/null || ! command -v curl >/dev/null; then
  apt-get update
  DEBIAN_FRONTEND=noninteractive apt-get install -y nginx curl ca-certificates
fi
base=/var/www/bettertimetable
release="8a63dd4-$(date -u +%Y%m%d%H%M%S)"
url=https://raw.githubusercontent.com/Leiou1939/BetterTimetable/8a63dd473942387ed35b4550751373357aa02a93/website
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
curl -fSL --retry 2 --connect-timeout 15 "$url/index.html" -o "$work/index.html"
curl -fSL --retry 2 --connect-timeout 15 "$url/logo.svg" -o "$work/logo.svg"
(cd "$work"; printf '%s\n' '66eefd36db8bbd733653d2bfb109515e9ddf7b7ce6da693db5856a807395d554  index.html' 'b1a2afa3fb7a36f725c4a23e20684fc00400aa568cc7ddb1d879fc5938f9ed82  logo.svg' | sha256sum -c -)
install -d -m 0755 "$base/releases/$release" "$base/staging" "$base/downloads"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/releases/$release/"
install -m 0644 "$work/index.html" "$work/logo.svg" "$base/staging/"
conf=/etc/nginx/sites-available/bettertimetable
if [[ ! -f "$conf" ]] || ! grep -Eq 'listen .*443|ssl_certificate' "$conf"; then
  if [[ -f "$conf" ]]; then cp -a "$conf" "$conf.bak.$release"; fi
  cat > "$conf" <<'NGINX'
server {
    listen 80;
    listen [::]:80;
    server_name bettertimetable.top www.bettertimetable.top 187.53.95.47;
    root /var/www/bettertimetable/current;
    index index.html;
    location / { try_files $uri $uri/ =404; }
    location /downloads/ { alias /var/www/bettertimetable/downloads/; autoindex off; }
}
NGINX
fi
stage=/etc/nginx/sites-available/bettertimetable-staging
cat > "$stage" <<'NGINX'
server {
    listen 127.0.0.1:8080;
    server_name localhost;
    root /var/www/bettertimetable/staging;
    index index.html;
    location / { try_files $uri $uri/ =404; }
}
NGINX
ln -sfn "$conf" /etc/nginx/sites-enabled/bettertimetable
ln -sfn "$stage" /etc/nginx/sites-enabled/bettertimetable-staging
if [[ -L /etc/nginx/sites-enabled/default ]] && [[ "$(readlink -f /etc/nginx/sites-enabled/default)" == /etc/nginx/sites-available/default ]]; then
  unlink /etc/nginx/sites-enabled/default
fi
if [[ -e "$base/current" && ! -L "$base/current" ]]; then
  echo "current is not a symlink. Stop before replacing existing directory." >&2
  exit 1
fi
nginx -t
ln -s "releases/$release" "$base/.current.$release"
mv -Tf "$base/.current.$release" "$base/current"
systemctl enable --now nginx
systemctl reload nginx
curl -fsS -H 'Host: localhost' http://127.0.0.1:8080/ -o "$work/staging-response.html"
cmp "$work/index.html" "$work/staging-response.html"
curl -fsSI -H 'Host: bettertimetable.top' http://127.0.0.1/
systemctl is-enabled nginx
systemctl is-active nginx
echo "SUCCESS: deployed $release; staging verified."
echo 'Next: install certbot and configure HTTPS after DNS has propagated.'
