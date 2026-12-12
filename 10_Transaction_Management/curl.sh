#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8090"

echo "== initial state (WIDGET stock seeded to 100) =="
curl -s "$BASE/tx/state"; echo

echo "== commit: order saved, inventory 100 -> 95, audit written =="
curl -s -X POST "$BASE/tx/ok"; echo

echo "== unchecked rollback: order + inventory undone; audit (REQUIRES_NEW) survives =="
curl -s -X POST "$BASE/tx/fail-unchecked"; echo

echo "== checked exception COMMITS by default (the trap): order persists =="
curl -s -X POST "$BASE/tx/fail-checked"; echo

echo "== rollbackFor=Exception.class: checked exception now rolls back =="
curl -s -X POST "$BASE/tx/fail-checked-fixed"; echo

echo "== swallowed exception -> proxy sees success -> COMMIT of half-done work =="
curl -s -X POST "$BASE/tx/swallowed"; echo

echo "== self-invocation bypasses the proxy -> saved order NOT rolled back =="
curl -s -X POST "$BASE/tx/self"; echo

echo "== fix: self-injected proxy -> save rolls back correctly =="
curl -s -X POST "$BASE/tx/self-fixed"; echo
