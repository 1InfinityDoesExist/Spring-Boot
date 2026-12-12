#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8087"
JAR="$(mktemp)"

echo "== singleton: same instanceId across calls, thread-safe hits++ =="
curl -s "$BASE/scopes/singleton"; echo
curl -s "$BASE/scopes/singleton"; echo

echo "== prototype-in-singleton: frozen repeats one id; provider/lookup/proxy stay fresh =="
curl -s "$BASE/scopes/prototype-in-singleton"; echo

echo "== request scope: inbound==outbound within a request, differs across requests =="
curl -s "$BASE/scopes/request"; echo
curl -s "$BASE/scopes/request"; echo

echo "== proxy reveal: injected beans are CGLIB scoped proxies =="
curl -s "$BASE/scopes/proxy"; echo

echo "== session scope: cart accumulates within one session (cookie jar) =="
curl -s -c "$JAR" -b "$JAR" -X POST "$BASE/scopes/session/items?item=book"; echo
curl -s -c "$JAR" -b "$JAR" -X POST "$BASE/scopes/session/items?item=pen"; echo
curl -s -c "$JAR" -b "$JAR" "$BASE/scopes/session"; echo
echo "-- a brand new session sees an empty cart --"
curl -s "$BASE/scopes/session"; echo

echo "== custom thread scope: one instance per worker thread =="
curl -s "$BASE/scopes/custom"; echo
rm -f "$JAR"
