# SB-17 · JPA & the Persistence Context — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 on in-memory H2. Every persistence-context mechanism is a
live endpoint that returns the *observed* result (SQL-statement counts come from Hibernate's
`Statistics`, so you don't have to squint at the console — though `show-sql` is on too).

Domain: `Customer` 1--* `CustomerOrder` 1--* `OrderItem` (`@OneToMany` / `@ManyToOne`, all LAZY).

## Run

    mvn -o spring-boot:run       # port 8097, ddl-auto=create-drop, open-in-view=false

Then `bash curl.sh`, or the endpoints below.

## What each endpoint demonstrates

| Mechanism (PDF section) | Endpoint | Observe |
| --- | --- | --- |
| Four entity states traced | `GET /api/jpa/states` | `managedNow` flips TRANSIENT→MANAGED→DETACHED→MANAGED(copy)→REMOVED |
| L1 cache = identity map | `GET /api/jpa/l1-cache/1` | `sqlStatements=1`, `sameInstance=true` (two `find()`, one SELECT) |
| Automatic dirty checking | `GET /api/jpa/dirty-checking/1` | `calledSave=false`, `updateStatementsAtFlush=1` |
| Flush modes AUTO vs COMMIT | `GET /api/jpa/flush-modes/1` | `commitModeSeesShipped=0`, `autoModeSeesShipped=1` |
| N+1 problem (the crime) | `GET /api/jpa/n-plus-1` | `sqlStatements` = 1 + N |
| Fix 1: JOIN FETCH | `GET /api/jpa/n-plus-1/join-fetch` | `sqlStatements=1` |
| Fix 2: @EntityGraph | `GET /api/jpa/n-plus-1/entity-graph` | `sqlStatements=1` |
| Fix 3: DTO projection | `GET /api/jpa/n-plus-1/projection` | `sqlStatements=1`, no entities |
| LazyInitializationException + fix | `GET /api/jpa/lazy-init/1` | `brokenPath` throws; `fixedPath` returns a DTO |
| merge() returns a COPY (trap) | `GET /api/jpa/merge-trap` | `mergeReturnedSameReference=false`, original still detached |
| getReference vs find | `GET /api/jpa/get-reference/1` | `getReferenceSqlStatements=0`, touch a field → `1` |

## Key ideas made observable

- **Identity map**: `find(1)` twice in one transaction returns the same object and runs one SELECT.
- **Write-behind + dirty checking**: mutate a managed entity, never call `save()`, and the UPDATE
  still fires at flush.
- **Flush modes**: AUTO flushes pending writes before a query that would otherwise read stale data;
  COMMIT does not.
- **N+1 is unread SQL**: the baseline counts `1 + N` statements; JOIN FETCH, `@EntityGraph`, and a
  DTO projection each collapse it to `1`. (`@BatchSize` is the fourth, fleet-wide, mitigation.)
- **LazyInitializationException** is an escaped-entity smell (`open-in-view=false`); the fix is to
  map to a DTO inside the transaction, not to re-open the session in the view.
- **merge returns a managed copy** — keep the return value; the original stays detached.
