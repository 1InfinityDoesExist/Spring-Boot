# SB-10 · Transaction Management — Deep Demo

A layered Spring Boot app (port 8090) on an in-memory H2 database that proves transactional behaviour by
observable state. Domain: place an order = save order + decrement inventory + write an audit row.
Every scenario `reset()`s first (orders/audit cleared, `WIDGET` stock back to 100) so results are repeatable.

## Run
```
mvn spring-boot:run
./curl.sh
```

## What each endpoint proves (watch `orders`, `inventoryAvailable`, `audit`)
| Endpoint | Mechanism |
|---|---|
| `GET  /tx/state` | Read-only view (`@Transactional(readOnly=true)`) of the DB. |
| `POST /tx/ok` | Commit: order saved, inventory 100 -> 95, audit written. |
| `POST /tx/fail-unchecked` | `RuntimeException` rolls back the order AND the inventory decrement (REQUIRED shares fate); the audit row (`REQUIRES_NEW`) survives. |
| `POST /tx/fail-checked` | The trap: a checked exception COMMITS by default -> the order persists despite the failure. |
| `POST /tx/fail-checked-fixed` | `@Transactional(rollbackFor = Exception.class)` -> the checked exception now rolls back. |
| `POST /tx/swallowed` | Exception caught inside the method -> the proxy sees a normal return -> half-done work COMMITS. |
| `POST /tx/self` | Self-invocation (`this.innerSaveThenThrow()`) bypasses the proxy -> no method transaction -> the saved order is NOT rolled back. |
| `POST /tx/self-fixed` | A self-injected `ObjectProvider<OrderService>` re-enters through the proxy -> the save rolls back correctly. |
| `POST /tx/reset` | Clear + reseed. |

## Mechanisms covered
`@Transactional` as an AOP proxy (`TransactionInterceptor`); commit vs rollback (unchecked rolls back,
checked commits, `rollbackFor`); the swallowed-exception commit; propagation `REQUIRED` (shared fate) vs
`REQUIRES_NEW` (independent audit that survives the caller's rollback); the self-invocation gotcha + fix;
`readOnly`. Atomicity is proven by the inventory count (95 on commit, restored to 100 on rollback).

## Layers
`entity` · `repository` (Spring Data JPA) · `service` (Order/Inventory/Audit/State + business boundary) ·
`config` (seed) · `web` (thin REST). Constructor injection throughout; records for DTOs.
