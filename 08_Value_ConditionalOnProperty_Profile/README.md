# SB-08 · @Value, @ConfigurationProperties, @ConditionalOnProperty & Profiles — Deep Demo

A Spring Boot app (port 8088) that makes externalized-configuration mechanics observable. One artifact,
values from outside, beans switched per environment.

## Run
```
mvn spring-boot:run                                         # default (no profile: !prod path)
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=dev
mvn spring-boot:run -Dspring-boot.run.arguments=--spring.profiles.active=prod
./curl.sh
```

## What each endpoint proves
| Endpoint | Mechanism |
|---|---|
| `GET /config/value` | `@Value("${app.motd:...}")` with a default + a SpEL `@Value("#{${pay.retry.attempts} * 2}")` computed value. |
| `GET /config/properties` | `@ConfigurationProperties(prefix="pay")` + `@Validated`: relaxed binding (`max-payload` -> `maxPayload`), type conversions `Duration` (`2s`) and `DataSize` (`10MB` -> bytes), a `List<String>`, and a nested `@Valid Retry`. |
| `GET /config/pricing` | `@ConditionalOnProperty(features.new-pricing)` swaps the `PricingEngine` bean: base/prod (`false`) -> V1, dev (`true`) -> V2. `matchIfMissing=true` keeps V1 as the default. |
| `GET /config/gateway` | `@Profile`: `FakePaymentGateway` (`@Profile("!prod")`) by default, `RealPaymentGateway` (`@Profile("prod")`) under prod. |
| `GET /config/profiles` | Active profiles + a profile-specific banner bean (`DevBanner` / `ProdBanner`). |
| `GET /config/audit` | `@ConditionalOnMissingBean` in a real `@AutoConfiguration`: the user's `UserAuditLogger` wins, the framework `DefaultAuditLogger` backs off. |
| `GET /config/precedence` | The PropertySources walk: reports the winning source for `demo.precedence.value` and the ordered source list. Override with `--demo.precedence.value=x` (CLI) or `DEMO_PRECEDENCE_VALUE=x` (env, relaxed binding) and watch the winner change. |

## Precedence ladder (proven live)
CLI args > env vars / `-D` > external files > packaged files > defaults; profile file beats base at each rung.
Also see `/actuator/env`, `/actuator/configprops`.

## Config files
`application.yml` (base) · `application-dev.yml` · `application-prod.yml` — profile files override the base.
Break a required property (blank `pay.url`) to see `@Validated` refuse startup (fail-fast).
