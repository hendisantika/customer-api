#!/usr/bin/env bash
#
# Deploy / update customer-api ke dev server dari mesin lokal (butuh akses SSH).
#
#   ./deploy/dev/deploy.sh            # pakai IMAGE_TAG di .env server (default latest)
#   ./deploy/dev/deploy.sh 15         # deploy tag tertentu, misalnya nomor run GitHub Actions
#
# Saat pertama kali, .env dibuat di server dengan password database acak.
set -Eeuo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT="$(cd "$HERE/../.." && pwd)"
SERVER="${SERVER:-deployer@149.41.201.203}"
DIR="${DIR:-customer-api}"
TAG="${1:-}"

echo ">> Upload file ke $SERVER:~/$DIR"
ssh "$SERVER" "mkdir -p ~/$DIR/nginx"
scp -q "$HERE/compose.yaml" "$HERE/.env.example" "$HERE/install-nginx.sh" "$HERE/ci-deploy.sh" "$SERVER:~/$DIR/"
scp -q "$ROOT/nginx/customers.jvm.my.id.conf" "$SERVER:~/$DIR/nginx/"

ssh "$SERVER" TAG="$TAG" DIR="$DIR" 'bash -s' <<'REMOTE'
set -Eeuo pipefail
cd ~/"$DIR"
chmod +x install-nginx.sh ci-deploy.sh
if [[ ! -f .env ]]; then
  sed "s|^POSTGRES_PASSWORD=.*|POSTGRES_PASSWORD=$(openssl rand -hex 24)|" .env.example > .env
  echo ">> .env baru dibuat dengan password database acak"
fi
chmod 600 .env
if [[ -n "$TAG" ]]; then sed -i "s|^IMAGE_TAG=.*|IMAGE_TAG=$TAG|" .env; fi
echo ">> IMAGE_TAG=$(grep '^IMAGE_TAG=' .env | cut -d= -f2)"
docker compose pull
docker compose up -d --remove-orphans
echo ">> Menunggu aplikasi siap ..."
for i in $(seq 1 60); do
  if curl -sf http://127.0.0.1:"$(grep '^APP_PORT=' .env | cut -d= -f2)"/actuator/health > /dev/null; then
    echo ">> Aplikasi UP"; docker compose ps; exit 0
  fi
  sleep 2
done
echo "!! Aplikasi belum UP dalam 120 detik"; docker compose logs --tail 50 app; exit 1
REMOTE
