# SB-14 · ResponseEntity & HTTP Status Codes — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 app (port 8094) — a layered Orders REST resource
(`controller → service → model/dto`) where every status code, the four ways to set the
response line, and content negotiation are observable with curl. Run `mvn -o spring-boot:run`,
then `curl.sh`.

## The full status-code map (per scenario)
| Scenario | Code | How | Endpoint |
| --- | --- | --- | --- |
| Created | 201 + `Location` | `ResponseEntity.created(uri)` | `POST /api/orders` |
| Read found | 200 + `ETag` + `Cache-Control` | `ResponseEntity.ok()...` | `GET /api/orders/{id}` |
| Not modified | 304 empty | `WebRequest.checkNotModified` | `GET` with `If-None-Match` |
| Deleted | 204 no body | `ResponseEntity.noContent()` | `DELETE /api/orders/{id}` |
| Async accepted | 202 + `Location` | `ResponseEntity.accepted()` | `POST /api/reports` |
| Malformed / bean-validation | 400 + field errors | `@Valid` → `MethodArgumentNotValidException` | `POST /api/orders` |
| Unauthenticated | 401 + `WWW-Authenticate` | `ResponseEntity.status(401)` | `GET /api/secure/whoami` |
| Forbidden | 403 | `ResponseEntity.status(403)` | same, with `X-Token` no role |
| Missing resource | 404 | `ResponseEntity.notFound()` / domain exception | `GET /api/orders/{id}` |
| State conflict | 409 problem+json | domain exception → advice | `POST /api/orders/{id}/cancel` (seed id=1 is SHIPPED) |
| Valid but rule-violating | 422 problem+json | `InsufficientStockException` | `POST /api/orders` (monitor, qty>3) |

`GET /api/status-map` returns this table plus the four confusion pairs as JSON.

## The four ways to set the response line
- **plain DTO** — always 200 (`GET /api/orders/{id}/strict` returns the view directly).
- **`@ResponseStatus`** — a fixed non-200 (`POST /api/orders/quick` → always 201, no Location).
- **`ResponseEntity<T>`** — status + headers vary per call (found-vs-404, Location, ETag, 202).
- **`ProblemDetail`** (RFC 9457) — the error path; `application/problem+json`, mapped once in
  `ApiExceptionAdvice`.

## The confusion pairs (observable)
- **401 vs 403** (WHO vs WHETHER): `GET /api/secure/whoami` with no token → 401; token but no
  `X-Role: ADMIN` → 403; both → 200.
- **400 vs 422** (SYNTAX vs SEMANTICS): blank/zero fields → 400 with field errors; a real product
  but quantity over stock → 422.
- **409 vs 422** (STATE vs CONTENT): cancelling an already-shipped order → 409.
- **200 vs 202 vs 204** (NOW vs LATER vs NOTHING): read → 200, report → 202, delete → 204.

## Content negotiation
`GET /api/orders/{id}` with `Accept: application/json` returns JSON; with `Accept: application/xml`
returns XML — same handler, the `HttpMessageConverter` is chosen by the `Accept` header
(`jackson-dataformat-xml` on the classpath).

## Errors live in one place
Controllers throw domain exceptions; `ApiExceptionAdvice` (`@RestControllerAdvice` extending
`ResponseEntityExceptionHandler`) maps them to `ProblemDetail` with the correct status — no
`ResponseEntity` ceremony in catch blocks. `spring.mvc.problemdetails.enabled=true` makes framework
errors (e.g. `ResponseStatusException`) emit problem+json too.
