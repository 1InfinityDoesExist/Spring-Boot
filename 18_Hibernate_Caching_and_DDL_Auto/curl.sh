#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8098"

echo "== L1: one transaction, two find(1), one SELECT, same instance =="
curl -s "$BASE/api/cache/l1/1"; echo

echo "== L2: two transactions, tx1 misses (1 SQL), tx2 hits shared L2 (0 SQL) =="
curl -s "$BASE/api/cache/l2/1"; echo

echo "== query cache: run 2 reuses the id-list, entities from L2 (0 SQL) =="
curl -s "$BASE/api/cache/query-cache"; echo

echo "== @Cacheable plan: MISS (slow, dbReads++) then HIT (fast, method skipped) =="
curl -s "$BASE/api/plans/gold"; echo
curl -s "$BASE/api/plans/gold"; echo

echo "== hit-ratio metric =="
curl -s "$BASE/api/plans/stats"; echo

echo "== @CacheEvict (delete-on-write): evict then re-read is a re-MISS =="
curl -s -X DELETE "$BASE/api/plans/gold"; echo
curl -s "$BASE/api/plans/gold"; echo

echo "== @CachePut (refresh-on-write) =="
curl -s -X POST "$BASE/api/plans/silver/refresh"; echo

echo "== ddl-auto: five modes explained + active mode + prod verdict =="
curl -s "$BASE/api/schema/ddl-auto"; echo

echo "== naming strategy: camelCase fields -> snake_case columns =="
curl -s "$BASE/api/schema/columns?table=plans"; echo
