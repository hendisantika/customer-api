#!/usr/bin/env bash
#
# Pasang vhost customer-api (customers.jvm.my.id) di nginx origin.
#
#   sudo ./install-nginx.sh            # pakai cert yang sudah ada, atau buat self-signed bila belum ada
#   sudo ./install-nginx.sh CRT KEY    # pasang Cloudflare Origin Certificate *.jvm.my.id (untuk Full strict)
#
# Kalau `nginx -t` gagal, semua perubahan dikembalikan.
set -Eeuo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CRT="${1:-}" KEY="${2:-}"
NAME="customers.jvm.my.id.conf"
SSL_PEM=/etc/nginx/ssl/jvm.my.id.pem
SSL_KEY=/etc/nginx/ssl/jvm.my.id.key

die() { echo "ERROR: $*" >&2; exit 1; }
[[ $EUID -eq 0 ]] || die "Jalankan dengan sudo."

# Lokasi conf: di server (~/customer-api/nginx/) atau di repo (deploy/dev -> ../../nginx/).
CONF=""
for c in "$HERE/nginx/$NAME" "$HERE/../../nginx/$NAME"; do [[ -f "$c" ]] && CONF="$c" && break; done
[[ -n "$CONF" ]] || die "File $NAME tidak ditemukan."

if [[ -n "$CRT" || -n "$KEY" ]]; then
  [[ -s "$CRT" && -s "$KEY" ]] || die "Pemakaian: sudo $0 [CRT KEY]"
  [[ "$(openssl x509 -in "$CRT" -noout -pubkey | sha256sum)" == "$(openssl pkey -in "$KEY" -pubout | sha256sum)" ]] \
    || die "Key tidak cocok dengan cert."
fi

BK="/etc/nginx/backup-customers-$(date +%Y%m%d-%H%M%S)"; mkdir -p "$BK"
FILES=("$SSL_PEM" "$SSL_KEY" "/etc/nginx/sites-available/$NAME" "/etc/nginx/sites-enabled/$NAME")
for f in "${FILES[@]}"; do [[ -e "$f" ]] && cp -a "$f" "$BK/$(basename "$f").orig"; done
rollback() {
  echo "!! nginx -t gagal, mengembalikan ..." >&2
  for f in "${FILES[@]}"; do
    if [[ -e "$BK/$(basename "$f").orig" ]]; then cp -a "$BK/$(basename "$f").orig" "$f"; else rm -f "$f"; fi
  done
}

if [[ -n "$CRT" ]]; then
  install -D -m 644 "$CRT" "$SSL_PEM"
  install -D -m 600 "$KEY" "$SSL_KEY"
  echo "Cert Cloudflare Origin dipasang ke $SSL_PEM"
elif [[ ! -s "$SSL_PEM" || ! -s "$SSL_KEY" ]]; then
  mkdir -p /etc/nginx/ssl
  openssl req -x509 -nodes -newkey rsa:2048 -days 3650 \
    -subj "/CN=*.jvm.my.id" -addext "subjectAltName=DNS:*.jvm.my.id,DNS:jvm.my.id" \
    -keyout "$SSL_KEY" -out "$SSL_PEM" 2>/dev/null
  chmod 600 "$SSL_KEY"; chmod 644 "$SSL_PEM"
  echo "PERINGATAN: cert self-signed dibuat. Cukup untuk Cloudflare SSL 'Flexible'/'Full'."
  echo "            Untuk 'Full (strict)': sudo $0 origin.crt origin.key (Cloudflare Origin Certificate *.jvm.my.id)."
fi

install -D -m 644 "$CONF" "/etc/nginx/sites-available/$NAME"
ln -sfn "/etc/nginx/sites-available/$NAME" "/etc/nginx/sites-enabled/$NAME"

if ! nginx -t; then rollback; exit 1; fi
systemctl reload nginx
echo "SELESAI: vhost customers aktif (:80 & :443 -> 127.0.0.1:8081). Backup: $BK"
