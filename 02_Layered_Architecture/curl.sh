#!/usr/bin/env bash
set -euo pipefail
BASE="${BASE:-http://localhost:8082}"

echo "# inventory before (WIDGET 5, GADGET 2)"
curl -s "$BASE/api/inventory"; echo

echo "# place an order -> 201 + Location, reserves 2 WIDGET atomically"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"orderRef":"REF-1","customerId":7,"sku":"WIDGET","item":"Blue Widget","quantity":2,"total":150.00}'

echo "# inventory after (WIDGET now 3)"
curl -s "$BASE/api/inventory"; echo

echo "# GET the order -> DTO only; internalCostPrice never leaks"
curl -s "$BASE/api/orders/1"; echo

echo "# duplicate orderRef -> 409 (native constraint translated to DataIntegrityViolationException)"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"orderRef":"REF-1","customerId":7,"sku":"WIDGET","item":"Dup","quantity":1,"total":10.00}'

echo "# insufficient stock -> 409 AND rollback (GADGET stays 2)"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"orderRef":"REF-2","customerId":7,"sku":"GADGET","item":"G","quantity":9,"total":10.00}'
curl -s "$BASE/api/inventory"; echo

echo "# over business limit -> 422"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"orderRef":"REF-3","customerId":7,"sku":"WIDGET","item":"W","quantity":1,"total":100001}'

echo "# validation failure -> 400"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"orderRef":"","customerId":-1,"sku":"","item":"","quantity":0,"total":-5}'

echo "# unknown id -> 404"
curl -s -w " [%{http_code}]\n" "$BASE/api/orders/999"

echo "# derived query: orders by customer"
curl -s "$BASE/api/orders?customerId=7"; echo
