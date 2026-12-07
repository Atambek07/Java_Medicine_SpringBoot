#!/usr/bin/env bash
#
# Проверка живого сервера аптеки (ЛР 8) через curl.
# Запуск: ./smoke_test.sh [baseUrl]
# По умолчанию baseUrl = http://localhost:8080.
#
# Скрипт не использует jq: проверяются только HTTP-коды. Для POST с верными
# данными дополнительно читается заголовок Location, чтобы удалить именно
# созданное лекарство. В конце печатается PASS/FAIL и код возврата.

set -euo pipefail

BASE="${1:-http://localhost:8080}"
BASE="${BASE%/}"

PASS=0
FAIL=0
HEADERS_FILE="$(mktemp)"
trap 'rm -f "$HEADERS_FILE"' EXIT

pass() {
    printf 'PASS  %s\n' "$1"
    PASS=$((PASS + 1))
}

fail() {
    printf 'FAIL  %s (ожидалось %s, получено %s)\n' "$1" "$2" "$3"
    FAIL=$((FAIL + 1))
}

check_code() {
    local name="$1"
    local expected="$2"
    local actual="$3"
    if [ "$actual" = "$expected" ]; then
        pass "$name"
    else
        fail "$name" "$expected" "$actual"
    fi
}

# Код ответа для запроса. Ошибка соединения даёт 000, а не падение скрипта.
request_code() {
    local method="$1"
    local url="$2"
    shift 2
    curl -sS --max-time 5 -o /dev/null -w '%{http_code}' \
        -X "$method" "$url" "$@" 2>/dev/null || true
}

echo "Проверка сервера: $BASE"
echo

# 1. Сервер отвечает и отдаёт список лекарств.
check_code "GET /medicines" "200" \
    "$(request_code GET "$BASE/medicines")"

# 2. POST с неверной ценой: правила модели должны дать 400.
check_code "POST /medicines (price=-5) -> 400" "400" \
    "$(request_code POST "$BASE/medicines" \
        -H 'Content-Type: application/json' \
        -d '{"name":"Тест","manufacturer":"Тест","price":-5,"quantity":10}')"

# 3. POST с верными данными: 201 и заголовок Location.
POST_CODE="$(curl -sS --max-time 5 -o /dev/null -D "$HEADERS_FILE" -w '%{http_code}' \
    -X POST "$BASE/medicines" \
    -H 'Content-Type: application/json' \
    -d '{"name":"Смоук Тест","manufacturer":"Тест","price":10.0,"quantity":5}' \
    2>/dev/null || true)"
check_code "POST /medicines (valid) -> 201" "201" "$POST_CODE"

LOCATION="$(awk 'tolower($1) == "location:" {print $2}' "$HEADERS_FILE" \
    | tr -d '\r' | tail -n 1)"
CREATED_ID=""
if [[ "$LOCATION" =~ /medicines/([0-9]+)$ ]]; then
    CREATED_ID="${BASH_REMATCH[1]}"
    pass "POST /medicines вернул Location: $LOCATION"
else
    fail "POST /medicines вернул Location" "/medicines/{id}" "${LOCATION:-пусто}"
    CREATED_ID="999999"
fi

# 4. PUT с неверными данными для существующего лекарства -> 400.
check_code "PUT /medicines/2 (price=-5) -> 400" "400" \
    "$(request_code PUT "$BASE/medicines/2" \
        -H 'Content-Type: application/json' \
        -d '{"name":"Ибупрофен","manufacturer":"Хемофарм","price":-5,"quantity":50}')"

# 5. PUT для несуществующего id -> 404 (404 проверяется раньше 400).
check_code "PUT /medicines/999 -> 404" "404" \
    "$(request_code PUT "$BASE/medicines/999" \
        -H 'Content-Type: application/json' \
        -d '{"name":"Тест","manufacturer":"Тест","price":1.0,"quantity":1}')"

# 6. Действие sell: успешная продажа.
check_code "POST /medicines/1/sell?count=1 -> 200" "200" \
    "$(request_code POST "$BASE/medicines/1/sell?count=1")"

# 7. Действие sell: не хватает упаковок -> 400.
check_code "POST /medicines/1/sell?count=1000 -> 400" "400" \
    "$(request_code POST "$BASE/medicines/1/sell?count=1000")"

# 8. Действие sell: несуществующий id -> 404.
check_code "POST /medicines/999/sell?count=1 -> 404" "404" \
    "$(request_code POST "$BASE/medicines/999/sell?count=1")"

# 9. Действие sell без обязательного параметра count -> 400 от Spring.
check_code "POST /medicines/1/sell (без count) -> 400" "400" \
    "$(request_code POST "$BASE/medicines/1/sell")"

# 10. DELETE созданного лекарства -> 204.
check_code "DELETE /medicines/$CREATED_ID -> 204" "204" \
    "$(request_code DELETE "$BASE/medicines/$CREATED_ID")"

# 11. Повторный DELETE -> 404.
check_code "DELETE /medicines/$CREATED_ID (повторно) -> 404" "404" \
    "$(request_code DELETE "$BASE/medicines/$CREATED_ID")"

# 12. OpenAPI JSON доступен.
check_code "GET /v3/api-docs -> 200" "200" \
    "$(request_code GET "$BASE/v3/api-docs")"

echo
echo "Итого: PASS=$PASS, FAIL=$FAIL"
if [ "$FAIL" -ne 0 ]; then
    echo "РЕЗУЛЬТАТ: FAIL"
    exit 1
fi
echo "РЕЗУЛЬТАТ: PASS"
exit 0
