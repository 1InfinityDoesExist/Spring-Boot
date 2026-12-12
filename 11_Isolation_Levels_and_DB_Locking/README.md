# SB-11 · Isolation Levels & DB Locking — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 app (H2 in-memory) that makes every mechanism from
the chapter observable: the three read phenomena and which isolation level stops each,
how `@Transactional(isolation=...)` reaches the JDBC connection, optimistic vs pessimistic
locking, the lost-update bug and three fixes, and deadlock by lock ordering.

Run: `mvn -o spring-boot:run` (port 8091). See `curl.sh`.

## 1. Read phenomena — which level stops each (`/anomaly/*`)
Two real connections on H2, stepped deterministically. Each call reports the observed reads
and whether the anomaly occurred.

| Phenomenon | Shown at | Prevented at |
| --- | --- | --- |
| Dirty read | `READ_UNCOMMITTED` (reads a rolled-back 999) | `READ_COMMITTED` |
| Non-repeatable read | `READ_COMMITTED` (100 then 150) | `REPEATABLE_READ` |
| Phantom read | `READ_COMMITTED` (1 row then 2) | `REPEATABLE_READ` / `SERIALIZABLE` |

`GET /anomaly/ladder` runs all six comparisons in one shot. H2 uses MVCC snapshots, so its
`REPEATABLE_READ` already pins phantoms — the demo proves it empirically rather than asserting it.

## 2. `@Transactional(isolation=...)` → the JDBC connection (`/isolation/proof`)
Three annotated methods read `Connection.getTransactionIsolation()` live from inside their
own transaction, proving the annotation is turned into `setTransactionIsolation(...)` before
your SQL runs (chapter section 12).

## 3. Lost update + three fixes (`/inventory/race/{strategy}`)
Fires N concurrent buyers at a single stock row and reports sold vs final stock.

- `naive` — read-modify-write with an absolute overwrite → **oversells** (the lost update).
- `optimistic` — JPA `@Version`, retried on `ObjectOptimisticLockingFailureException`.
- `pessimistic` — `@Lock(PESSIMISTIC_WRITE)` → `SELECT ... FOR UPDATE`, buyers wait their turn.
- `atomic` — one conditional `UPDATE ... WHERE stock >= 1` (rows_updated tells you who won).

Only `naive` oversells; the three fixes sell exactly the available units and never go negative.

## 4. Deadlock by lock ordering (`/deadlock/*`)
Two transfers touch the same two rows in opposite order.

- `POST /deadlock/argument-order` — inconsistent order forms a cycle → H2 kills one victim.
- `POST /deadlock/sorted-order` — both lock the lowest id first → no cycle, both complete.

## Notes
- Self-invocation would bypass the `@Transactional` proxy, so the concurrency orchestration
  lives in separate beans (`ConcurrencyRunner`, `DeadlockRunner`) that call the transactional
  methods through the proxy — otherwise no locks would be held and the demos would be silent.
- Hikari pool is raised to 50 so the race demos have enough connections.
