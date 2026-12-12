#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8097"

echo "== four entity states traced =="
curl -s "$BASE/api/jpa/states"; echo

echo "== L1 cache: two find(1), one SELECT, same instance =="
curl -s "$BASE/api/jpa/l1-cache/1"; echo

echo "== dirty checking: mutate managed entity, UPDATE at flush, no save() =="
curl -s "$BASE/api/jpa/dirty-checking/1"; echo

echo "== flush modes: COMMIT sees 0, AUTO flushes and sees 1 =="
curl -s "$BASE/api/jpa/flush-modes/1"; echo

echo "== N+1 baseline (count the SQL statements) =="
curl -s "$BASE/api/jpa/n-plus-1"; echo
echo "== fix 1 JOIN FETCH =="
curl -s "$BASE/api/jpa/n-plus-1/join-fetch"; echo
echo "== fix 2 @EntityGraph =="
curl -s "$BASE/api/jpa/n-plus-1/entity-graph"; echo
echo "== fix 3 DTO projection =="
curl -s "$BASE/api/jpa/n-plus-1/projection"; echo

echo "== LazyInitializationException, then the DTO fix =="
curl -s "$BASE/api/jpa/lazy-init/1"; echo

echo "== merge() returns a managed COPY (the trap) =="
curl -s "$BASE/api/jpa/merge-trap"; echo

echo "== getReference (0 SQL) vs touching a field (1 SQL) =="
curl -s "$BASE/api/jpa/get-reference/1"; echo
