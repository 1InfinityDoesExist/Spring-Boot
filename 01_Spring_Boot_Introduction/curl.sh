#!/usr/bin/env bash
set -euo pipefail
BASE="${BASE:-http://localhost:8080}"

echo "# proof it boots (JSON via auto-configured Jackson)"
curl -s "$BASE/hello"; echo

echo "# the three pillars"
curl -s "$BASE/intro/pillars"; echo

echo "# @SpringBootApplication decomposed at runtime"
curl -s "$BASE/intro/app-annotations"; echo

echo "# the six startup phases (also printed as phase 2/4/6 logs on boot)"
curl -s "$BASE/intro/startup-phases"; echo

echo "# which NotificationGateway is active (default = auto-configured)"
curl -s "$BASE/intro/notification-gateway"; echo

echo "# how many beans Boot wired for you"
curl -s "$BASE/intro/bean-count"; echo

echo "# layered REST: list prices"
curl -s "$BASE/prices"; echo

echo "# quote a known sku"
curl -s "$BASE/prices/SKU-COFFEE"; echo

echo "# 404 from @RestControllerAdvice"
curl -s -w " [%{http_code}]\n" "$BASE/prices/NOPE"

echo "# 400 from @Valid"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/prices" \
  -H 'Content-Type: application/json' -d '{"sku":"","amount":-1,"currency":null}'

echo "# 201 Created"
curl -s -w " [%{http_code}]\n" -X POST "$BASE/prices" \
  -H 'Content-Type: application/json' -d '{"sku":"SKU-PEN","amount":2.25,"currency":"USD"}'

echo "# actuator + the conditions evaluation report"
curl -s "$BASE/actuator/health"; echo
curl -s "$BASE/actuator/conditions" | head -c 400; echo
