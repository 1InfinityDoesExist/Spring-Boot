# SB-12 · @Async & Thread Pools — Deep Demo

Runnable Spring Boot 3.5.4 / Java 21 app (port 8092) where every async mechanism is observable
through thread names, timings, and counters. Run `mvn -o spring-boot:run`, then `curl.sh`.

`@EnableAsync` + `@EnableScheduling` are on the application. Pools are defined in `AsyncConfig`
(`workPool`, `abortPool`, `callerRunsPool`, `mdcPool`, `plainPool`); the default executor and a
recording `AsyncUncaughtExceptionHandler` are wired through `AsyncConfigurer`.

## What each endpoint proves
- `GET /fanout` — three `@Async` `CompletableFuture` calls + `allOf`; elapsed ≈ 300ms (the max),
  not 900ms (the sum). Results show `work-N` thread names.
- `GET /proxy/compare` — the self-invocation gotcha: an external call runs on a pool thread,
  a self-invoked call runs **synchronously on the request thread** because it bypasses the proxy.
- `POST /fire-forget/void?fail=true` — a `void` `@Async` exception has no caller, so it lands in
  the `AsyncUncaughtExceptionHandler`; the endpoint reports the recorded lost exception.
- `POST /fire-forget/future?fail=true` — a `CompletableFuture` return **carries** the exception;
  `handle()` recovers it.
- `GET /context/mdc` — a `TaskDecorator` copies MDC to the worker (`T-42 on mdc-1`); the plain
  pool loses it (`MISSING on plain-1`). A new thread is a new world.
- `POST /pool/saturate/abort?tasks=12` — fill order core → queue → max → reject: with
  core=2, queue=2 only 4 run, the other 8 are **rejected** (AbortPolicy).
- `POST /pool/saturate/callerRuns?tasks=12` — same pool shape, but overflow runs on the
  **caller thread** (CallerRunsPolicy backpressure).
- `GET /schedule/status` — `@Scheduled(fixedRate=1000)` ticking on the single-threaded
  `scheduling-1` scheduler.

## Pool sizing (from the chapter)
`abortPool`/`callerRunsPool` are deliberately tiny (core=2, max=2, queue=2) so saturation is
visible. `workPool` is core=4/max=8/queue=50 with CallerRuns. Queues are always bounded — an
unbounded queue means `maxPoolSize` never engages and overload becomes a slow heap death.

## Gotchas demonstrated (not just described)
- Self-invocation bypasses the proxy → runs sync (`/proxy/compare`).
- `void` async exceptions vanish into the handler (`/fire-forget/void`).
- ThreadLocal context (MDC) does not cross the async boundary without a decorator (`/context/mdc`).
- Fill order is core → queue → max → reject (`/pool/saturate/*`).
