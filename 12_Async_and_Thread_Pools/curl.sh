#!/usr/bin/env bash
set -euo pipefail
BASE=${BASE:-http://localhost:8092}

echo "== CompletableFuture fan-out: elapsed ~= max(300), not sum(900) =="
curl -s "$BASE/fanout"; echo

echo "== self-invocation bypasses the proxy (runs sync on the request thread) =="
curl -s "$BASE/proxy/compare"; echo

echo "== void @Async exception vanishes into the AsyncUncaughtExceptionHandler =="
curl -s -X POST "$BASE/fire-forget/void?fail=true"; echo

echo "== CompletableFuture return carries the exception (handle recovers) =="
curl -s -X POST "$BASE/fire-forget/future?fail=true"; echo

echo "== context propagation: MDC survives with a TaskDecorator, lost without =="
curl -s "$BASE/context/mdc"; echo

echo "== pool fill order + rejection (AbortPolicy) =="
curl -s -X POST "$BASE/pool/saturate/abort?tasks=12"; echo

echo "== pool fill order + backpressure (CallerRunsPolicy) =="
curl -s -X POST "$BASE/pool/saturate/callerRuns?tasks=12"; echo

echo "== @Scheduled heartbeat (single-threaded scheduler) =="
curl -s "$BASE/schedule/status"; echo
