#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8096"

echo "== query + RowMapper (list) =="
curl -s "$BASE/api/orders"; echo

echo "== raw JDBC boilerplate (the 'before') =="
curl -s "$BASE/api/orders/raw?status=PAID"; echo

echo "== queryForObject single row (404 on missing) =="
curl -s "$BASE/api/orders/1"; echo
curl -s -o /dev/null -w "missing id -> HTTP %{http_code}\n" "$BASE/api/orders/999"

echo "== ResultSetExtractor: order + lines folded into one graph =="
curl -s "$BASE/api/orders/1/full"; echo

echo "== queryForObject single value (COUNT) =="
curl -s "$BASE/api/orders/count?status=PAID"; echo

echo "== NamedParameterJdbcTemplate (:names) =="
curl -s "$BASE/api/orders/search?status=PAID&minTotal=1000"; echo

echo "== RowCallbackHandler (per-row side effect) =="
curl -s "$BASE/api/orders/export"; echo

echo "== KeyHolder: generated id in one round trip =="
curl -s -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"customerId":1,"total":2599.00}'; echo

echo "== optimistic guard: conditional UPDATE, run twice =="
curl -s -X PUT "$BASE/api/orders/3/status?from=NEW&to=PAID"; echo
curl -s -X PUT "$BASE/api/orders/3/status?from=NEW&to=PAID"; echo

echo "== @Transactional transfer: commit, then rollback on failure =="
curl -s -X POST "$BASE/api/orders/transfer?from=1&to=2&amount=100"; echo
curl -s -o /dev/null -w "fail=true -> HTTP %{http_code} (rolled back)\n" \
  -X POST "$BASE/api/orders/transfer?from=1&to=2&amount=100&fail=true"

echo "== batchUpdate vs loop — compare millis =="
curl -s -X POST "$BASE/api/orders/bulk?n=5000&batch=false"; echo
curl -s -X POST "$BASE/api/orders/bulk?n=5000&batch=true"; echo

echo "== exception translation: duplicate email -> 409 =="
curl -s -X POST "$BASE/api/customers" -H 'Content-Type: application/json' \
  -d '{"email":"new@codivora.dev","name":"New User"}'; echo
curl -s -o /dev/null -w "duplicate email -> HTTP %{http_code}\n" \
  -X POST "$BASE/api/customers" -H 'Content-Type: application/json' \
  -d '{"email":"ada@codivora.dev","name":"Dup"}'
