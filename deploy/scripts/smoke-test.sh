#!/usr/bin/env bash
# Smoke test do ambiente local: confere containers, painéis e uma operação real em cada
# serviço, imprimindo só uma linha OK/FAIL por item. A saída vai direto para o "Como testar" do PR.
#
# Uso (a partir da raiz do repositório, com a stack já no ar):
#   deploy/scripts/smoke-test.sh                       # usa deploy/.env
#   deploy/scripts/smoke-test.sh --env-file deploy/.env --env-file /tmp/extra.env
#   deploy/scripts/smoke-test.sh --persistence         # também faz down + up e confere os dados
set -uo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
COMPOSE_FILE="$ROOT/deploy/docker-compose.yml"
ENV_FILES=()
PERSISTENCE=false

while [ $# -gt 0 ]; do
  case "$1" in
    --env-file) ENV_FILES+=("$2"); shift 2 ;;
    --persistence) PERSISTENCE=true; shift ;;
    *) echo "Unknown argument: $1" >&2; exit 2 ;;
  esac
done
[ ${#ENV_FILES[@]} -eq 0 ] && ENV_FILES=("$ROOT/deploy/.env")

DC=(docker compose -f "$COMPOSE_FILE")
for f in "${ENV_FILES[@]}"; do
  DC+=(--env-file "$f")
  # Carrega as credenciais para as chamadas feitas daqui (curl, mongosh, aws-cli).
  set -a; . "$f"; set +a
done

FAILURES=0
ok()   { printf 'OK    %s\n' "$1"; }
fail() { printf 'FAIL  %s\n' "$1"; FAILURES=$((FAILURES + 1)); }
check() { local name="$1"; shift; if "$@" >/dev/null 2>&1; then ok "$name"; else fail "$name"; fi; }
http_200() { [ "$(curl -s -o /dev/null -w '%{http_code}' "$@")" = "200" ]; }

# Espera até nenhum container estar em "starting" (máx. 180 s).
wait_healthy() {
  local i
  for i in $(seq 1 60); do
    "${DC[@]}" ps -a --format '{{.Status}}' | grep -q 'starting' || return 0
    sleep 3
  done
  return 1
}

# Uma linha por container: healthy e sem reinícios, ou tarefa única com Exited (0).
check_containers() {
  local id line name state health code restarts
  for id in $("${DC[@]}" ps -aq); do
    line="$(docker inspect -f '{{.Name}} {{.State.Status}} {{if .State.Health}}{{.State.Health.Status}}{{else}}-{{end}} {{.State.ExitCode}} {{.RestartCount}}' "$id")"
    read -r name state health code restarts <<<"$line"
    name="${name#/}"
    if [ "$state" = "exited" ]; then
      [ "$code" = "0" ] && ok "$name exited (0)" || fail "$name exited ($code)"
    elif [ "$health" = "healthy" ] && [ "$restarts" = "0" ]; then
      ok "$name healthy"
    else
      fail "$name $state/$health restarts=$restarts"
    fi
  done
}

mongo_eval() {
  "${DC[@]}" exec -T mongo mongosh --quiet --authenticationDatabase admin \
    -u "$MONGO_ROOT_USER" -p "$MONGO_ROOT_PASSWORD" --eval "$1"
}

aws_s3() {
  docker run --rm -i --network finance-net \
    -e AWS_ACCESS_KEY_ID="$RUSTFS_ACCESS_KEY" -e AWS_SECRET_ACCESS_KEY="$RUSTFS_SECRET_KEY" \
    -e AWS_DEFAULT_REGION=us-east-1 amazon/aws-cli:2.43.5 --endpoint-url http://rustfs:9000 "$@"
}

MARKER="smoke-$(date +%s)"

send_mail() {
  printf 'Subject: %s\r\n\r\nsmoke test\r\n' "$MARKER" |
    curl -s smtp://localhost:1025 --mail-from smoke@finance.local --mail-rcpt dev@finance.local -T -
}
mail_exists() {
  curl -s "http://localhost:8025/api/v1/search?query=subject:$MARKER" | grep -q '"messages_count":[1-9]'
}
mail_roundtrip() { send_mail && sleep 1 && mail_exists; }
rs_primary()     { mongo_eval 'rs.status().myState' | grep -qx 1; }
s3_upload()      { echo "$MARKER" | aws_s3 s3 cp - "s3://$RUSTFS_BUCKET_RECEIPTS/smoke/$MARKER.txt"; }

wait_healthy || fail "containers still starting after 180 s"
check_containers

echo "--- MongoDB"
check "replica set rs0 primary" rs_primary
check "multi-document transaction" mongo_eval '
  const s = db.getMongo().startSession(); const c = s.getDatabase("smoke").items;
  s.startTransaction(); c.insertOne({ a: 1 }); c.insertOne({ b: 2 }); s.commitTransaction();
  const n = db.getSiblingDB("smoke").items.countDocuments(); db.getSiblingDB("smoke").dropDatabase();
  if (n !== 2) quit(1);'

echo "--- RabbitMQ"
check "management UI 15672" http_200 http://localhost:15672/
check "exchange finance.events" http_200 -u "$RABBITMQ_USER:$RABBITMQ_PASSWORD" http://localhost:15672/api/exchanges/%2F/finance.events

echo "--- RustFS"
check "health 9000" http_200 http://localhost:9000/health/ready
check "console 9001" http_200 http://localhost:9001/rustfs/console/
check "bucket $RUSTFS_BUCKET_RECEIPTS" aws_s3 s3api head-bucket --bucket "$RUSTFS_BUCKET_RECEIPTS"
check "upload to $RUSTFS_BUCKET_RECEIPTS" s3_upload

echo "--- Mailpit"
check "panel 8025" http_200 http://localhost:8025/
check "readyz" http_200 http://localhost:8025/readyz
check "SMTP 1025 delivers to panel" mail_roundtrip

if $PERSISTENCE; then
  echo "--- Persistence (down + up)"
  "${DC[@]}" down >/dev/null 2>&1
  "${DC[@]}" up -d >/dev/null 2>&1
  wait_healthy || fail "containers still starting after 180 s"
  check_containers
  check "object survives restart" aws_s3 s3api head-object --bucket "$RUSTFS_BUCKET_RECEIPTS" --key "smoke/$MARKER.txt"
  check "email survives restart" mail_exists
fi

# Limpeza dos dados de teste.
aws_s3 s3 rm "s3://$RUSTFS_BUCKET_RECEIPTS/smoke/$MARKER.txt" >/dev/null 2>&1
curl -s -X DELETE "http://localhost:8025/api/v1/search?query=subject:$MARKER" >/dev/null

echo "---"
if [ "$FAILURES" -eq 0 ]; then echo "Smoke test passed"; else echo "Smoke test failed: $FAILURES check(s)"; fi
exit $(( FAILURES > 0 ))
