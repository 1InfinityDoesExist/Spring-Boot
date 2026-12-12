#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8088"

echo "== @Value: default + SpEL computed =="
curl -s "$BASE/config/value"; echo

echo "== @ConfigurationProperties: relaxed binding, Duration, DataSize, List, nested =="
curl -s "$BASE/config/properties"; echo

echo "== @ConditionalOnProperty: which PricingEngine bean is active =="
curl -s "$BASE/config/pricing"; echo

echo "== @Profile: which PaymentGateway + active profiles =="
curl -s "$BASE/config/gateway"; echo

echo "== profile-specific banner bean =="
curl -s "$BASE/config/profiles"; echo

echo "== @ConditionalOnMissingBean: user bean wins, auto-config default backs off =="
curl -s "$BASE/config/audit"; echo

echo "== precedence: winning PropertySource for demo.precedence.value =="
curl -s "$BASE/config/precedence"; echo

echo
echo "Try the switches (restart with each):"
echo "  mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev    # V2 pricing, dev motd"
echo "  mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=prod   # REAL gateway, prod motd"
echo "  DEMO_PRECEDENCE_VALUE=from-env mvn spring-boot:run                              # env beats file (precedence)"
echo "  mvn spring-boot:run -Dspring-boot.run.arguments=--demo.precedence.value=from-cli  # CLI beats all"
