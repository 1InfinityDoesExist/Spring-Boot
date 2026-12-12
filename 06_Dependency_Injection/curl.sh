#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8086"

echo "== resolution: @Primary vs @Qualifier vs custom qualifier =="
curl -s "$BASE/di/resolve"; echo

echo "== registry: List/Map collection injection, @Order =="
curl -s "$BASE/di/registry"; echo

echo "== route a UPI payment (valid body) =="
curl -s -X POST "$BASE/di/pay/upi" -H 'Content-Type: application/json' \
  -d '{"reference":"ORD-1","amount":1500}'; echo

echo "== route a CARD payment =="
curl -s -X POST "$BASE/di/pay/card" -H 'Content-Type: application/json' \
  -d '{"reference":"ORD-2","amount":9900}'; echo

echo "== unknown method -> 400 from @RestControllerAdvice =="
curl -s -X POST "$BASE/di/pay/crypto" -H 'Content-Type: application/json' \
  -d '{"reference":"ORD-3","amount":10}'; echo

echo "== invalid body (amount<=0, blank ref) -> 400 validation =="
curl -s -X POST "$BASE/di/pay/upi" -H 'Content-Type: application/json' \
  -d '{"reference":"","amount":-5}'; echo

echo "== injection styles =="
curl -s "$BASE/di/styles"; echo

echo "== prototype-in-singleton: frozen vs fresh (run twice, frozen stays, fresh changes) =="
curl -s "$BASE/di/scope/prototype"; echo
curl -s "$BASE/di/scope/prototype"; echo

echo "== circular dependencies: constructor fails, field resolves, @Lazy resolves =="
curl -s "$BASE/di/cycle"; echo

echo "== dependency graph: leaf-first build order =="
curl -s "$BASE/di/graph"; echo
