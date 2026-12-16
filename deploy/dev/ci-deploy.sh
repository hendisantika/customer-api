#!/usr/bin/env bash
# Deploy customer-api dari GitHub Actions.
#
# Dipanggil lewat forced command SSH di ~/.ssh/authorized_keys (key khusus CI):
#   restrict,command="/home/deployer/customer-api/ci-deploy.sh" ssh-ed25519 AAAA... github-actions@customer-api
# Satu-satunya input adalah SSH_ORIGINAL_COMMAND = nomor run GitHub Actions (tag image).
# Key CI tidak bisa membuka shell, port forwarding, atau menjalankan perintah lain.
set -euo pipefail

cd "$(dirname "$(readlink -f "$0")")"

TAG="${SSH_ORIGINAL_COMMAND:-${1:-}}"
if [[ ! "$TAG" =~ ^[0-9]{1,10}$ ]]; then
  echo "Tag tidak valid: '${TAG}'. Harus nomor run GitHub Actions, mis. 17." >&2
  exit 2
fi

# Satu deploy dalam satu waktu.
exec 9>.ci-deploy.lock
flock -w 300 9 || { echo "Deploy lain masih berjalan" >&2; exit 3; }

[ -f .env ] || { echo ".env tidak ada di $(pwd)" >&2; exit 4; }
PREV=$(sed -n 's/^IMAGE_TAG=//p' .env)
APP_PORT=$(sed -n 's/^APP_PORT=//p' .env); APP_PORT=${APP_PORT:-8081}

set_tag() {
  if grep -q '^IMAGE_TAG=' .env; then sed -i "s/^IMAGE_TAG=.*/IMAGE_TAG=$1/" .env; else echo "IMAGE_TAG=$1" >> .env; fi
}

healthy() {
  for _ in $(seq 1 45); do
    local body
    body=$(curl -fs "http://127.0.0.1:${APP_PORT}/actuator/health" || true)
    if [[ "$body" == *'"status":"UP"'* ]]; then return 0; fi
    sleep 2
  done
  return 1
}

echo "Deploy hendisantika/customer-api:${TAG} (sebelumnya: ${PREV:-?})"
set_tag "$TAG"
if docker compose pull app && docker compose up -d --remove-orphans && healthy; then
  echo "OK: customer-api:${TAG} UP"
  docker image prune -f --filter "label=org.opencontainers.image.source=https://github.com/hendisantika/customer-api" >/dev/null || true
  exit 0
fi

echo "GAGAL: customer-api:${TAG} tidak UP. Log terakhir:" >&2
docker compose logs --tail 40 app >&2 || true
if [ -n "$PREV" ] && [ "$PREV" != "$TAG" ]; then
  echo "Rollback ke customer-api:${PREV}" >&2
  set_tag "$PREV"
  docker compose up -d --remove-orphans && healthy && echo "Rollback OK: ${PREV} UP" >&2
fi
exit 1
