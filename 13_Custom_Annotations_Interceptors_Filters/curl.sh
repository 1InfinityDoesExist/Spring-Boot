#!/usr/bin/env bash
set -euo pipefail
BASE=${BASE:-http://localhost:8093}

echo "== the onion: ring order down to the controller =="
curl -s "$BASE/onion" -H "X-User: alice"; echo

echo "== the full onion incl. reverse unwind (previous request) =="
curl -s "$BASE/trace/last"; echo

echo "== correlation-id + elapsed headers on every response =="
curl -s -D - -o /dev/null "$BASE/me" -H "X-User: bob" | grep -iE "X-Correlation-Id|X-Elapsed"

echo "== @CurrentUser argument resolver =="
curl -s "$BASE/me" -H "X-User: bob"; echo

echo "== @RequiresRole interceptor gate: 403 without ADMIN, 200 with =="
curl -s -o /dev/null -w "no-role -> %{http_code}\n" "$BASE/admin" -H "X-User: bob"
curl -s -o /dev/null -w "admin   -> %{http_code}\n" "$BASE/admin" -H "X-User: bob" -H "X-Role: ADMIN"

echo "== @RateLimited aspect: 5/min then 429 (via @RestControllerAdvice) =="
for i in $(seq 1 7); do curl -s -o /dev/null -w "call$i=%{http_code} " "$BASE/quote" -H "X-User: carol"; done; echo
