#!/usr/bin/env bash
set -euo pipefail
B="${BASE:-http://localhost:8084}"

echo "# @PathVariable + content negotiation: JSON"
curl -s -H 'Accept: application/json' "$B/api/products/1"; echo
echo "# same handler, Accept: application/xml -> XML"
curl -s -H 'Accept: application/xml' "$B/api/products/1"; echo
echo "# Accept: text/csv -> 406"
curl -s -o /dev/null -w "  status=%{http_code}\n" -H 'Accept: text/csv' "$B/api/products/1"

echo "# @RequestParam paging + @RequestHeader; note X-Correlation-Id from the filter"
curl -s -D - "$B/api/products?page=0&size=2&category=ELECTRONICS" | grep -i 'X-Correlation-Id'
curl -s "$B/api/products?page=0&size=2&category=ELECTRONICS"; echo
echo "# params narrowing: ?q="
curl -s "$B/api/products?q=novel"; echo

echo "# POST -> 201 + Location (ResponseEntity)"
curl -s -D - -X POST "$B/api/products" -H 'Content-Type: application/json' \
  -d '{"sku":"SKU-NEW","name":"Gadget","price":42.00,"category":"ELECTRONICS"}' | grep -iE 'HTTP/|Location'
echo "# POST /quick -> 201 (@ResponseStatus)"
curl -s -o /dev/null -w "  status=%{http_code}\n" -X POST "$B/api/products/quick" \
  -H 'Content-Type: application/json' -d '{"sku":"SKU-Q","name":"Quick","price":5.00,"category":"BOOKS"}'
echo "# DELETE -> 204"
curl -s -o /dev/null -w "  status=%{http_code}\n" -X DELETE "$B/api/products/3"

echo "# text/plain label + @RequestHeader Accept-Language"
curl -s -H 'Accept-Language: fr' "$B/api/products/1/label"; echo
echo "# whoami: @CookieValue + @RequestHeader"
curl -s -H 'X-Client: mobile' --cookie 'session=abc123' "$B/api/products/whoami"; echo

echo
echo "# --- the status-per-stage map ---"
echo "# 404 handling"
curl -s -o /dev/null -w "  %{http_code}\n" "$B/api/products/999"
echo "# 405 mapping: verb"
curl -s -o /dev/null -w "  %{http_code}\n" -X PATCH "$B/api/products/1"
echo "# 400 binding: validation"
curl -s -o /dev/null -w "  %{http_code}\n" -X POST "$B/api/products" -H 'Content-Type: application/json' \
  -d '{"sku":"","name":"","price":-1,"category":null}'
echo "# 400 binding: body parse"
curl -s -o /dev/null -w "  %{http_code}\n" -X POST "$B/api/products" -H 'Content-Type: application/json' -d '{bad'
echo "# 400 binding: path conversion"
curl -s -o /dev/null -w "  %{http_code}\n" "$B/api/products/abc"
echo "# 415 binding: Content-Type (consumes)"
curl -s -o /dev/null -w "  %{http_code}\n" -X POST "$B/api/products" -H 'Content-Type: text/plain' -d 'hi'
