#!/usr/bin/env bash
set -euo pipefail
B="${BASE:-http://localhost:8085}"

echo "# the complete ordered lifecycle recital (birth to death, captured at startup)"
curl -s "$B/beans/lifecycle"; echo

echo "# FactoryBean: product vs the factory itself (& trick)"
curl -s "$B/beans/factory-bean"; echo

echo "# @Configuration(proxyBeanMethods=true): inter-@Bean call returns the singleton"
curl -s "$B/beans/config-proxy"; echo

echo "# scopes: singleton shared, prototype fresh per lookup"
curl -s "$B/beans/scopes"; echo

echo "# the container: ApplicationContext = BeanFactory + eager singletons + events"
curl -s "$B/beans/container"; echo

echo
echo "# The recital also prints to the console on 'mvn spring-boot:run' (grep for 'lifecycle')."
