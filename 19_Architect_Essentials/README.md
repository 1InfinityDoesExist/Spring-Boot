# SB-19 · Architect Essentials — Capstone Demo

One small-but-real layered order service composing the whole series: correlation filter (MDC) →
controller (`@Valid`, 201 + Location) → `@Transactional` service (atomic, with the **outbox
pattern**) → JPA repositories, `@Cacheable` read, `@RestControllerAdvice` + RFC-7807
`ProblemDetail`, validated config with profiles, Actuator health (liveness/readiness) and a custom
Micrometer metric. Spring Boot 3.5.4 / Java 21 on H2, fully offline.

## Run

    mvn -o spring-boot:run                              # port 8099, default profile
    mvn -o spring-boot:run -Dspring-boot.run.profiles=dev   # override config via profile

Then `bash curl.sh`, or the endpoints below.

## The full request trace (PDF §2) + status-per-layer map

| Layer | Endpoint / trigger | Result |
| --- | --- | --- |
| Correlation filter (MDC + `X-Correlation-Id`) | every request | header on every response, `[cid=..]` on every log line |
| Controller `@Valid` → **400** | `POST /api/orders {"quantity":0}` | ProblemDetail, `correlationId` |
| Service business rule → **409** | `POST /api/orders` qty > stock | `Conflict` |
| Config-driven rule → **422** | `POST /api/orders` qty > `shop.max-quantity-per-order` | `Unprocessable Entity` |
| Not found → **404** | `GET /api/orders/999` | `Not Found` |
| Happy path → **201 + Location** | `POST /api/orders {"productId":1,"quantity":2}` | `OrderView` DTO |
| Rollback → **500**, atomic | `POST /api/orders?fail=true` | order + stock + outbox all roll back |

## Cross-cutting concerns demonstrated

- **Transactions (atomicity)**: `place()` decrements stock, saves the order, and writes an outbox
  event in ONE `@Transactional`. `?fail=true` throws after the writes → **everything rolls back**
  (verify: `GET /api/products/1` stock unchanged; `GET /api/ops/outbox` has no event).
- **Outbox pattern (reliable events, PDF §10)**: the `OrderCreated` event is a DB row committed
  with the order — no dual-write. A `@Scheduled` `OutboxRelay` flips `PENDING → SENT` and
  "publishes" (see the log line). This is the fix for "rolled-back order, email sent anyway".
  `GET /api/ops/outbox`.
- **Caching (§8)**: `GET /api/products/{id}` is `@Cacheable` (Caffeine, `maximumSize` +
  `expireAfterWrite` TTL). A cache hit skips the method — and never opens a transaction.
- **Exception handling (§4)**: one `@RestControllerAdvice` returns RFC-7807 `ProblemDetail` with a
  `correlationId`, mapping each layer's failure to the right status (400/404/409/422/500).
- **Config + profiles (§5)**: `@ConfigurationProperties(prefix="shop")` is `@Validated` (fail-fast);
  `application-dev/-prod.properties` override values. `GET /api/ops/config`.
- **Observability**: correlation id via MDC; custom Micrometer counter `shop.orders.placed`
  (`GET /actuator/metrics/shop.orders.placed`).
- **Health / probes (§12)**: custom `ShopHealthIndicator` + liveness/readiness split
  (`/actuator/health`, `/actuator/health/liveness`, `/actuator/health/readiness`).
- **Graceful shutdown (§12)**: `server.shutdown=graceful` + `timeout-per-shutdown-phase`.

## The composite gotchas (PDF §16)

- **Cache hit → no transaction opened** (`@Cacheable` sits outside `@Transactional`).
- **Rolled-back order never emits an event** — the outbox row is in the same transaction.
- **Correlation id dies at the thread boundary** — the relay runs on a `scheduling-` thread with an
  empty `[cid=]`; propagating it needs a `TaskDecorator` (the MDC×Async crossing).

## Proxy stack ordering (PDF §3)

Security → Cache → Transaction (outer→inner): each ring vetoes the more expensive ring inside it.
All are the same AOP-proxy machinery, so one checklist (public / external call / bean-managed) and
one gotcha (self-invocation) apply to every annotation.
