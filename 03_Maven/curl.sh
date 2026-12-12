#!/usr/bin/env bash
set -euo pipefail
BASE="${BASE:-http://localhost:8083}"

echo "# app is up (embedded server from the fat jar)"
curl -s "$BASE/ping"; echo

echo "# three reactor-built modules wired at runtime (app -> service -> common -> guava)"
curl -s "$BASE/maven/cross-module"; echo

echo "# dependency scopes, observable on the runtime classpath"
echo "#   guava = compile transitive (visible), h2 = runtime (visible), junit = test (NOT visible)"
curl -s "$BASE/maven/scopes"; echo

echo "# coordinates injected at build time by Maven resource filtering"
curl -s "$BASE/maven/build-info"; echo

echo
echo "# --- build-time commands (run from the demo/ root) ---"
echo "mvn -o compile                       # reactor build order: common -> service -> app"
echo "mvn dependency:tree                  # the full transitive graph"
echo "mvn help:effective-pom | head -60    # the pom after parent inheritance merges"
echo "unzip -p maven-app/target/sb03-maven-app-1.0.0.jar META-INF/MANIFEST.MF | grep Class"
