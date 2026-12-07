#!/usr/bin/env bash
# Запуск всего проекта одной командой: сервер ЛР 10 + веб-интерфейс.
#   ./run.sh            сервер на :8080, интерфейс на :5173
#   PORT=8081 ./run.sh  другой порт сервера
# Ctrl+C останавливает оба процесса.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
PORT="${PORT:-8080}"

command -v mvn >/dev/null || { echo "Нужен Maven (mvn) и JDK 17+"; exit 1; }
command -v npm >/dev/null || { echo "Нужен Node.js 20+ (npm)"; exit 1; }

cleanup() {
  trap - EXIT INT TERM
  kill 0 2>/dev/null || true
}
trap cleanup EXIT INT TERM

echo "▶ Сервер ЛР 10 на http://localhost:$PORT"
(cd "$ROOT/lab/lr10" && mvn -q spring-boot:run -Dspring-boot.run.arguments="--server.port=$PORT") &

echo "▶ Ожидание сервера…"
for _ in $(seq 1 90); do
  curl -sf "http://localhost:$PORT/hello" >/dev/null && break
  sleep 1
done
curl -sf "http://localhost:$PORT/hello" >/dev/null || { echo "Сервер не запустился за 90 с"; exit 1; }

cd "$ROOT/lab/frontend"
[ -d node_modules ] || npm ci
echo "▶ Интерфейс на http://localhost:5173  (Swagger: http://localhost:$PORT/swagger-ui.html)"
API_TARGET="http://localhost:$PORT" npx vite --port 5173
