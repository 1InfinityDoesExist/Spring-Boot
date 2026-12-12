#!/usr/bin/env bash
set -euo pipefail
B=${BASE:-http://localhost:8094}

echo "== 201 + Location (create) =="
curl -s -D - -o /dev/null -X POST $B/api/orders -H 'Content-Type: application/json' \
  -d '{"customer":"alice","product":"keyboard","quantity":2}' | grep -iE "HTTP/|Location"

echo "== 400 malformed (bean-validation field errors) =="
curl -s -X POST $B/api/orders -H 'Content-Type: application/json' \
  -d '{"customer":"","product":"keyboard","quantity":0}'; echo

echo "== 404 unknown product · 422 over stock (monitor stock=3) =="
curl -s -o /dev/null -w "unknown-product -> %{http_code}\n" -X POST $B/api/orders \
  -H 'Content-Type: application/json' -d '{"customer":"b","product":"ghost","quantity":1}'
curl -s -X POST $B/api/orders -H 'Content-Type: application/json' \
  -d '{"customer":"b","product":"monitor","quantity":5}'; echo

echo "== 409 cancel an already-shipped order (seed id=1) =="
curl -s -X POST $B/api/orders/1/cancel; echo

echo "== 200 read + ETag, then 304 with If-None-Match =="
ET=$(curl -s -D - -o /dev/null $B/api/orders/1 | grep -i etag | tr -d '\r' | awk '{print $2}')
echo "etag=$ET"; curl -s -o /dev/null -w "conditional GET -> %{http_code}\n" $B/api/orders/1 -H "If-None-Match: $ET"

echo "== content negotiation: JSON vs XML =="
curl -s $B/api/orders/1 -H 'Accept: application/json'; echo
curl -s $B/api/orders/1 -H 'Accept: application/xml'; echo

echo "== 204 delete · 202 async report =="
curl -s -o /dev/null -w "delete -> %{http_code}\n" -X DELETE $B/api/orders/2
curl -s -D - -o /dev/null -X POST $B/api/reports | grep -iE "HTTP/|Location"

echo "== four ways: @ResponseStatus 201 · ResponseStatusException 404 =="
curl -s -o /dev/null -w "quick(@ResponseStatus) -> %{http_code}\n" -X POST $B/api/orders/quick \
  -H 'Content-Type: application/json' -d '{"customer":"z","product":"keyboard","quantity":1}'
curl -s -o /dev/null -w "strict(ResponseStatusException) -> %{http_code}\n" $B/api/orders/999/strict

echo "== 401 vs 403 vs 200 (WHO vs WHETHER) =="
curl -s -o /dev/null -w "no-token=%{http_code} " $B/api/secure/whoami
curl -s -o /dev/null -w "token-no-role=%{http_code} " $B/api/secure/whoami -H 'X-Token: u1'
curl -s -o /dev/null -w "admin=%{http_code}\n" $B/api/secure/whoami -H 'X-Token: u1' -H 'X-Role: ADMIN'

echo "== the full status map =="
curl -s $B/api/status-map; echo
