#!/usr/bin/env bash
set -euo pipefail
B=${BASE:-http://localhost:8095}

echo "== 404 via base ApiException handler (handledBy shows which handler ran) =="
curl -s $B/api/orders/9; echo

echo "== 422 via the MOST SPECIFIC handler (InsufficientStock) =="
curl -s -X POST $B/api/orders -H 'Content-Type: application/json' \
  -d '{"customer":"a","item":"keyboard","quantity":9}'; echo

echo "== 409 duplicate (base handler again) =="
curl -s -X POST "$B/api/orders/duplicate?idempotencyKey=k9"; echo

echo "== 400 body validation: field errors =="
curl -s -X POST $B/api/orders -H 'Content-Type: application/json' \
  -d '{"customer":"","item":"","quantity":0}'; echo

echo "== 400 param validation (the ConstraintViolation twin) =="
curl -s "$B/api/orders/search?limit=-1"; echo

echo "== local beats global: same exception, controller-local handler wins =="
curl -s $B/api/special/9; echo

echo "== ResponseStatusException -> 418 problem+json =="
curl -s $B/api/orders/teapot; echo

echo "== catch-all 500: secret in the message must NOT leak (only a reference) =="
curl -s $B/api/orders/boom; echo

echo "== framework exceptions for free (405 / 415 / 400 / 404) =="
curl -s -o /dev/null -w "wrong-verb   -> %{http_code}\n" -X DELETE $B/api/orders/1
curl -s -o /dev/null -w "wrong-type   -> %{http_code}\n" -X POST $B/api/orders -H 'Content-Type: text/plain' -d 'x'
curl -s -o /dev/null -w "bad-json     -> %{http_code}\n" -X POST $B/api/orders -H 'Content-Type: application/json' -d '{bad'
curl -s -o /dev/null -w "no-handler   -> %{http_code}\n" $B/api/nothing
