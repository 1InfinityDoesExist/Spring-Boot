#!/usr/bin/env bash
set -euo pipefail
BASE=${BASE:-http://localhost:8091}

echo "== read phenomena: which isolation level stops each =="
curl -s "$BASE/anomaly/ladder" | jq -c '.[]' 2>/dev/null || curl -s "$BASE/anomaly/ladder"
echo

echo "== individual phenomena (override the level) =="
curl -s "$BASE/anomaly/dirty-read?level=READ_UNCOMMITTED"; echo
curl -s "$BASE/anomaly/dirty-read?level=READ_COMMITTED"; echo
curl -s "$BASE/anomaly/non-repeatable-read?level=READ_COMMITTED"; echo
curl -s "$BASE/anomaly/non-repeatable-read?level=REPEATABLE_READ"; echo
curl -s "$BASE/anomaly/phantom-read?level=READ_COMMITTED"; echo
curl -s "$BASE/anomaly/phantom-read?level=SERIALIZABLE"; echo

echo "== @Transactional(isolation=...) reaches the JDBC connection =="
curl -s "$BASE/isolation/proof"; echo

echo "== lost update: naive oversells, the three fixes do not =="
curl -s -X POST "$BASE/inventory/race/naive?buyers=20&stock=5"; echo
curl -s -X POST "$BASE/inventory/race/optimistic?buyers=20&stock=5"; echo
curl -s -X POST "$BASE/inventory/race/pessimistic?buyers=20&stock=5"; echo
curl -s -X POST "$BASE/inventory/race/atomic?buyers=20&stock=5"; echo

echo "== deadlock: inconsistent order vs sorted order =="
curl -s -X POST "$BASE/deadlock/argument-order"; echo
curl -s -X POST "$BASE/deadlock/sorted-order"; echo
