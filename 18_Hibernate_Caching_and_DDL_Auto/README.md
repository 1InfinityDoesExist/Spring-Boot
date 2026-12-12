# SB-18 · Hibernate Caching, DDL-Auto & Spring Cache — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 on H2. Demonstrates **all four cache layers with REAL
providers** (not mocks): L1 (persistence context), L2 (Hibernate second-level via JCache +
Ehcache3), the query cache, and Spring `@Cacheable` (Caffeine) — plus `ddl-auto` and the naming
strategy. SQL counts and L2/query-cache hit counts come from Hibernate `Statistics`.

## Run

    mvn -o spring-boot:run       # port 8098

Then `bash curl.sh`, or the endpoints below.

## The four cache layers (each returns observed counts)

| Layer (PDF §) | Endpoint | Observe |
| --- | --- | --- |
| **L1** — persistence context, per-transaction, always on | `GET /api/cache/l1/1` | `sqlStatements=1`, `sameInstance=true` |
| **L2** — shared entity state by id, across transactions (`@Cache` READ_ONLY on `Country`) | `GET /api/cache/l2/1` | `firstTransactionSql=1`, `secondTransactionSql=0`, `l2Hits=1` |
| **Query cache** — result-id list, needs L2 | `GET /api/cache/query-cache` | `firstRunSql=1`, `secondRunSql=0`, `queryCacheHits=1` |
| **@Cacheable** — method result, above JPA (Caffeine) | `GET /api/plans/gold` | first call `MISS` (~150ms, `dbReads++`), repeat `HIT` (~0ms) |

L2 provider wiring (see startup log): `JCacheRegionFactory` + Ehcache3 creates regions `country`,
`default-query-results-region`, `default-update-timestamps-region`.

## Spring Cache annotations

| Annotation | Endpoint |
| --- | --- |
| `@Cacheable(sync=true)` read-through | `GET /api/plans/{code}` |
| `@CachePut` refresh-on-write | `POST /api/plans/{code}/refresh` |
| `@CacheEvict` delete-on-write | `DELETE /api/plans/{code}` |
| `@CacheEvict(allEntries=true)` | `DELETE /api/plans` |
| hit-ratio metric (Caffeine `recordStats`) | `GET /api/plans/stats` |

## ddl-auto & naming strategy

| Topic | Endpoint |
| --- | --- |
| Five `ddl-auto` values explained + active mode + prod verdict | `GET /api/schema/ddl-auto` |
| Physical column names (naming strategy) | `GET /api/schema/columns?table=plans` |

The active mode is `create-drop` (the startup log shows `create table countries` /
`create table plans` — the "create" behaviour, live). To see the other modes, flip
`spring.jpa.hibernate.ddl-auto` in `application.properties`:

- `validate` against an unmigrated DB → app **refuses to start** ("missing table") — the fail-fast
  tripwire. This is why prod uses `validate` **and** Flyway/Liquibase owns the schema.
- `update` → additive-only, but no review/history/rollback and it drifts across environments.

The naming endpoint proves the default `CamelCaseToUnderscoresNamingStrategy`: entity fields
`displayName` / `monthlyPrice` / `trialDays` become columns `DISPLAY_NAME` / `MONTHLY_PRICE` /
`TRIAL_DAYS`.

## Key ideas

- **Four caches, one order**: `@Cacheable` (L0) → L1 → L2 → query cache → DB; different scope, key,
  and invalidation each.
- **L2's bypass hole**: a `JdbcTemplate`/bulk-JPQL/other-app write never updates L2 → confident
  staleness. That is why L2 is reserved for read-mostly reference data (here `Country` READ_ONLY),
  and `@Cacheable` + explicit TTL/eviction is the modern workhorse.
- **@Cacheable is not Hibernate**: it caches the method result and skips JPA entirely on a hit.
- **ddl-auto in prod = `validate` + migrations**, never `update`.
