#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8099"

echo "== 1. place order: 201 + Location + X-Correlation-Id header =="
curl -s -i -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":2}' | sed -n '1,6p'; echo

echo "== 2. get order (DTO out) =="
curl -s "$BASE/api/orders/1"; echo

echo "== 3. product read (@Cacheable, cache hit skips the method) =="
curl -s "$BASE/api/products/1"; echo

echo "== 4. validation -> 400 ProblemDetail with correlationId =="
curl -s -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":0}'; echo

echo "== 5. insufficient stock -> 409 =="
curl -s -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"productId":2,"quantity":99}'; echo

echo "== 6. quantity over configured limit -> 422 (config-driven) =="
curl -s -X POST "$BASE/api/orders" -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":250}'; echo

echo "== 7. not found -> 404 =="
curl -s "$BASE/api/orders/999"; echo

echo "== 8. rollback: fail=true -> 500; order + stock + outbox all roll back =="
curl -s -X POST "$BASE/api/orders?fail=true" -H 'Content-Type: application/json' \
  -d '{"productId":1,"quantity":3}'; echo
echo "   product 1 stock unchanged (proof of rollback):"
curl -s "$BASE/api/products/1"; echo

echo "== 9. outbox: relay flipped the committed event PENDING -> SENT (wait ~2s) =="
sleep 3
curl -s "$BASE/api/ops/outbox"; echo

echo "== 10. config: active profiles + @Validated properties =="
curl -s "$BASE/api/ops/config"; echo

echo "== 11. actuator health (custom shop indicator + liveness/readiness) =="
curl -s "$BASE/actuator/health"; echo
curl -s "$BASE/actuator/health/liveness"; echo
curl -s "$BASE/actuator/health/readiness"; echo

echo "== 12. custom metric: orders placed (failed order did NOT increment) =="
curl -s "$BASE/actuator/metrics/shop.orders.placed"; echo
