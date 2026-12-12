# SB-15 · Global Exception Handling — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 app (port 8095). Controllers only throw; one
`@RestControllerAdvice` maps every exception to an RFC 9457 `ProblemDetail`. Every response carries
a `handledBy` property so you can see exactly which handler ran. Run `mvn -o spring-boot:run`, then
`curl.sh`.

## Domain-exception hierarchy (throw meaning, map once)
`ApiException` (abstract, carries status + type slug + title) → `OrderNotFoundException` (404),
`InsufficientStockException` (422, with requested/available), `DuplicateOrderException` (409).
The advice has one handler for the base `ApiException` that reads the exception's own status.

## Resolution rules — all observable via `handledBy`
- **Rule 1, most-specific wins**: `InsufficientStockException` (422) hits its own `handleStock`;
  `OrderNotFoundException` / `DuplicateOrderException` fall to the base `handleApi` (closest ancestor);
  an `IllegalStateException` falls to the `Exception` catch-all. Three depths, one hierarchy walk.
- **Rule 2, local beats global**: `GET /api/special/{id}` throws `OrderNotFoundException`, but a
  controller-local `@ExceptionHandler` answers instead of the global advice.
- **Rule 3, ordering**: the global advice is `@Order(LOWEST_PRECEDENCE)`; a scoped advice or a local
  handler outranks it.
- **Rule 4, handlers stay boring**: no I/O in handlers — a throw inside a handler would become a raw 500.

## Validation — both twins, one shape
- `@Valid @RequestBody` → `MethodArgumentNotValidException` → `{errors:[{field,message,rejected}]}`
  (overriding `ResponseEntityExceptionHandler.handleMethodArgumentNotValid`).
- `@Validated` + `@Min` on a `@RequestParam` → `ConstraintViolationException` → the same shape.
  Body-validation and param-validation are different exceptions; both are handled.

## The toolbox
- **`ProblemDetail` everywhere** — the standard `application/problem+json` body, the modern default.
- **`ResponseStatusException`** — `GET /api/orders/teapot` throws it; the framework maps it to 418
  problem+json (it is closer to `ErrorResponseException` than to the `Exception` catch-all, so the
  catch-all does not shadow it).
- **`ResponseEntityExceptionHandler` base class** — inherited handlers turn framework exceptions into
  problem+json for free: wrong verb → 405, wrong `Content-Type` → 415, malformed JSON → 400,
  unknown path → 404.

## Security discipline (log the truth, return a reference)
`GET /api/orders/boom` throws with a secret in the message (`db-password=hunter2`). The catch-all
logs the full exception (secret included) and returns only a short `reference`; the secret never
appears in the response body. `server.error.include-stacktrace=never` keeps traces off the wire.

## What advice cannot catch (documented, per the chapter)
Exceptions thrown in servlet **filters** (e.g. Spring Security) run before the DispatcherServlet, so
this advice never sees them — they need `AuthenticationEntryPoint` (401) / `AccessDeniedHandler` (403).
`@Async` exceptions are on another thread. Note: a broad `@ExceptionHandler(Exception.class)` would
shadow `@ResponseStatus`-annotated exceptions (resolver #2), which is why domain exceptions here carry
their status on the `ApiException` base instead.
