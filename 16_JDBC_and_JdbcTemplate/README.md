# SB-16 · JDBC & JdbcTemplate — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 demo on in-memory H2. Every mechanism from the
chapter is a live, observable endpoint.

## Run

    mvn -o spring-boot:run       # port 8096, H2 in-memory, schema.sql + data.sql auto-run

Then use `curl.sh` (or the commands below).

## What each endpoint demonstrates

| Mechanism (PDF section) | Endpoint |
| --- | --- |
| `query` + `RowMapper` → list | `GET /api/orders` |
| Raw JDBC boilerplate (the "before": borrow/execute/close ×3) | `GET /api/orders/raw?status=PAID` |
| `queryForObject` single row, `EmptyResultDataAccessException` → 404 | `GET /api/orders/{id}` |
| `ResultSetExtractor` — JOIN rows folded into one object graph | `GET /api/orders/{id}/full` |
| `queryForObject` single value (COUNT) | `GET /api/orders/count?status=PAID` |
| `NamedParameterJdbcTemplate` + `MapSqlParameterSource` (`:names`) | `GET /api/orders/search?status=PAID&minTotal=1000` |
| `RowCallbackHandler` — per-row side effect, no list built | `GET /api/orders/export` |
| `KeyHolder` + `RETURN_GENERATED_KEYS` — new id in one round trip | `POST /api/orders` |
| `update` row-count as optimistic guard (conditional UPDATE) | `PUT /api/orders/{id}/status?from=NEW&to=PAID` |
| `@Transactional` + thread-bound connection (atomic 2 updates, rollback) | `POST /api/orders/transfer?from=1&to=2&amount=100&fail=false` |
| `batchUpdate` vs loop — the 100× round-trip lesson, timed | `POST /api/orders/bulk?n=5000&batch=true` |
| `SQLException` → `DataAccessException` translation (`DuplicateKeyException` → 409) | `POST /api/customers` (duplicate email) |

## Key ideas made observable

- **Template Method**: `OrderJdbcRepository` supplies only SQL + `RowMapper`; the framework owns
  borrow/execute/map/translate/close. Compare with `RawJdbcOrderRepository` (the 25-line "before").
- **Optimistic guard**: `PUT .../status?from=NEW&to=PAID` returns `updated:0` on the second call —
  the row count is the lost-update guard.
- **Batch = network economics**: run `bulk?batch=false` then `bulk?batch=true` and compare `millis`.
- **Translation catches by meaning**: registering a duplicate email surfaces `DuplicateKeyException`
  (DB-agnostic), mapped to HTTP 409 — you never catch raw `SQLException`.
- **Pool knobs**: HikariCP sizing in `application.properties` (fixed size = cores×2 territory,
  fail-fast `connection-timeout`, `leak-detection-threshold`).
