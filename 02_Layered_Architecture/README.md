# SB-02 · Layered Architecture — Demo

A runnable Spring Boot 3.5.4 / Java 21 order service that demonstrates every mechanism from the
chapter: Controller -> Service -> Repository with the dependency arrow pointing one way through
interfaces (DIP), DTOs at the boundary, `@Transactional` atomicity in the service, `@Repository`
exception translation, and cross-cutting concerns in AOP rather than in a layer.

## The layers and their single jobs

| Layer | Package | Job |
| --- | --- | --- |
| Controller | `web` | HTTP <-> DTO, `@Valid` trigger, status codes. No business logic. |
| Service | `service` | Business rules + the `@Transactional` boundary. `OrderService` interface + `OrderServiceImpl`. |
| Repository | `repository` | Data access only. Spring Data `JpaRepository` — declared, not implemented. |
| Domain | `domain` | JPA entities; kept inside, never serialized. |
| DTO | `dto` | The API contract (records); the only thing that reaches JSON. |

## Chapter mechanisms and where to see them

- **Request walked through the layers**: `POST /api/orders` -> `OrderController` -> `OrderService`
  (interface) -> `OrderServiceImpl` -> `OrderRepository` (Spring Data proxy) -> H2.
- **DIP / interface-based design**: `OrderController` injects the `OrderService` interface; the
  boot log prints `controller injected OrderServiceImpl$$SpringCGLIB$$0` — a proxy behind the
  interface. The Mockito test (`src/test`) wires a fake repository with no Spring, no DB.
- **Spring Data forges the repository**: `OrderRepository` is an interface with a derived query
  `findByCustomerId` — no implementation is written; `GET /api/orders?customerId=7` runs it.
- **DTOs at the boundary (schema-leak failure)**: `OrderEntity` carries `internalCostPrice`; the
  `OrderResponse` record omits it, so `GET /api/orders/1` never leaks it to clients.
- **`@Transactional` atomicity**: `place()` reserves inventory then saves the order in one unit of
  work. Ordering `GADGET` (stock 2) with quantity 9 fails and rolls back — inventory stays 2
  (`GET /api/inventory` before/after proves it).
- **`@Repository` exception translation**: posting a duplicate `orderRef` raises a native
  constraint violation that Spring translates to `DataIntegrityViolationException`, mapped to
  `409` by the advice.
- **Cross-cutting concern in AOP**: `LayerTracingAspect` wraps every `OrderService` method with
  around advice (see `cross-cutting: entering/exiting service ...` in the log) — logging lives in
  one aspect, not smeared across the layers.
- **Stereotypes**: `@RestController` (web binding + JSON), `@Service` (tx home), Spring Data
  repositories are `@Repository` implicitly (translation for free).

## HTTP semantics

| Case | Status |
| --- | --- |
| Created | 201 + `Location` |
| Bean Validation failure | 400 |
| Business rule (over limit) | 422 |
| Insufficient stock / duplicate ref | 409 |
| Unknown id | 404 |

## Run

```
mvn spring-boot:run     # H2 in-memory, port 8082
./curl.sh
mvn -q -o compile       # offline compile
mvn test                # the DIP/testability payoff: service unit test with a mocked repository
```

PDF chapter: `../02_Layered_Architecture.pdf`
