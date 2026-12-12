# SB-13 · Custom Annotations, Interceptors & Filters — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 app (port 8093) that makes the three interception rings and
their ordering observable, and shows custom annotations driving behavior. Run `mvn -o spring-boot:run`,
then `curl.sh`.

## The onion (the marquee mechanism)
A `TraceRecorder` (thread-local list) is appended to by every ring as one request passes through.

- `GET /onion` returns `traceSoFar` — the order up to the controller:
  `FILTER[correlation] → FILTER[timing] → INTERCEPTOR preHandle → ASPECT @Audited before → METHOD body → ASPECT @Audited after`.
- `GET /trace/last` returns the **full** order of the previous tracked request, including the reverse
  unwind: `... → INTERCEPTOR postHandle → INTERCEPTOR afterCompletion → FILTER[timing] exit → FILTER[correlation] exit`.

This proves: down through the rings in registration order, up through them in reverse; `afterCompletion`
runs last; `postHandle` runs after the REST body is already serialized.

## The three rings
- **Filters** (servlet ring): `CorrelationIdFilter` (`@Order 1`, outer) stamps `X-Correlation-Id` + MDC;
  `TimingFilter` (`@Order 2`, inner) wraps the response with `ContentCachingResponseWrapper` so it can
  add `X-Elapsed-Ms` after timing without the already-committed-response trap. Lower `@Order` = more outer.
- **Interceptor** (MVC ring): `RingInterceptor` implements all three callbacks and reads the handler's
  `@RequiresRole` annotation — the superpower filters lack (the handler is known).
- **Aspects** (bean-method ring): `AuditAspect` (`@Audited`) and `RateLimitAspect` (`@RateLimited`) read
  their annotations by reflection via `@Around("@annotation(...)")`.

## Custom annotations driving behavior
- `@RequiresRole("ADMIN")` on `/admin` — the interceptor returns 403 unless `X-Role: ADMIN` is present.
- `@RateLimited(perMinute=5)` on the quote service — the aspect enforces a token bucket; the 6th call in
  a minute throws `TooManyRequestsException`, mapped to **429 + Retry-After** by `@RestControllerAdvice`.
- `@Audited` on the onion service — recorded by the audit aspect.
- `@CurrentUser` parameter — a `HandlerMethodArgumentResolver` injects the user from `X-User`, so the
  controller signature stays clean (`me(@CurrentUser String user)`).

## Endpoints
| Method | Path | Shows |
| --- | --- | --- |
| GET | `/onion` | ring order up to the controller |
| GET | `/trace/last` | full ring order incl. reverse unwind |
| GET | `/admin` | `@RequiresRole` interceptor gate (403 / 200) |
| GET | `/quote` | `@RateLimited` aspect (200 x5 then 429) |
| GET | `/me` | `@CurrentUser` argument resolver |

Every response carries `X-Correlation-Id` and `X-Elapsed-Ms`.

## Notes
- `@Retention(RUNTIME)` on every annotation — CLASS retention would be invisible to reflection.
- The trace filter skips `/trace/**` so reading the last trace never clobbers it.
- Aspects advise **services**, not controllers, to keep AOP off the request-mapping path.
