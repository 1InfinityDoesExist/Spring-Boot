#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8089"

echo "== the bean is a CGLIB proxy, not your class =="
curl -s "$BASE/aop/proxy"; echo

echo "== @Timed through the proxy: @Around wraps @Before/@AfterReturning =="
curl -s "$BASE/aop/timed"; echo

echo "== self-invocation bypass: this.transfer() -> no @Timed entry =="
curl -s "$BASE/aop/self"; echo

echo "== the fix: self-injected proxy -> inner transfer IS timed =="
curl -s "$BASE/aop/self-fixed"; echo

echo "== final method: CGLIB cannot override it -> advice silently skipped =="
curl -s "$BASE/aop/final"; echo

echo "== @Around retry: fails twice (seen by @AfterThrowing), succeeds on attempt 3 =="
curl -s "$BASE/aop/retry"; echo

echo "== advice ordering: Security(1) outer, Timing(2), Logging(3) inner =="
curl -s "$BASE/aop/order"; echo

echo "== @AfterThrowing observes the thrown exception =="
curl -s "$BASE/aop/throwing"; echo
