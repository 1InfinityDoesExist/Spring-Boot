# SB-09 · AOP (Aspect-Oriented Programming) — Deep Demo

A Spring Boot app (port 8089) where every AOP mechanism is observable through a shared advice trace.

## Run
```
mvn spring-boot:run
./curl.sh
```

## Aspects
- `TimingAspect` (`@Around` on `@annotation(Timed)`, `@Order(2)`) - the real cross-cut: times a call.
- `LoggingAspect` (`@Before` + `@AfterReturning` + `@AfterThrowing` on `execution(* ...service.*.*(..))`, `@Order(3)`).
- `SecurityAspect` (`@Around` on `@annotation(Secured)`, `@Order(1)` - outer ring).
- `RetryAspect` (`@Around` on `@annotation(Retryable)`, `@Order(0)`) - re-invokes `proceed()` until success.

## What each endpoint proves
| Endpoint | Mechanism |
|---|---|
| `GET /aop/proxy` | The bean is a CGLIB proxy (`...$$SpringCGLIB$$0`); `isAopProxy` / `isCglibProxy` true. |
| `GET /aop/timed` | External call goes through the proxy -> `@Timed` fires; trace shows `@Around` wrapping `@Before`/`@AfterReturning`. |
| `GET /aop/self` | Self-invocation bypass: `this.transfer()` never crosses the proxy boundary -> no `@Timed` entry. |
| `GET /aop/self-fixed` | The fix: a self-injected `ObjectProvider<AccountService>` re-enters through the proxy -> inner `transfer` is timed. |
| `GET /aop/final` | `final` method can't be overridden by CGLIB -> advice silently skipped (empty trace). |
| `GET /aop/retry` | `@Around` retry: attempts 1 and 2 throw (seen by `@AfterThrowing`), attempt 3 succeeds. |
| `GET /aop/order` | Advice ordering: `@Secured`(1, outer) wraps `@Timed`(2) wraps logging(3) - a clean nesting trace. |
| `GET /aop/throwing` | `@AfterThrowing` observes the exception thrown by the target. |

## Key ideas shown
Pointcuts (`@annotation(...)` and `execution(...)`), the five advice styles, the proxy boundary, the two
proxy limits (self-invocation, final/private), interceptor-chain ordering via `@Order`, and a genuine
retry/timing cross-cut. `@Transactional`/`@Async`/`@Cacheable` are this same machinery.
