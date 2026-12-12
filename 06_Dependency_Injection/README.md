# SB-06 · Dependency Injection — Deep Demo

A layered Spring Boot app (port 8086) that makes every DI mechanism from the chapter observable.

## Run
```
mvn spring-boot:run
./curl.sh
```

## What each endpoint proves
| Endpoint | Mechanism |
|---|---|
| `GET /di/resolve` | Resolution order: `@Primary` (UPI) is the default, `@Qualifier("card")` beats `@Primary`, a custom `@NetBanking` qualifier selects the third impl. |
| `GET /di/registry` | Collection injection: `PaymentRouter` takes `List<PaymentClient>`, indexes it into an `EnumMap`, ordered by `@Order` (UPI, CARD, NETBANKING). The plugin/strategy pattern. |
| `POST /di/pay/{method}` | Routing through the injected map; `@Valid` request body; unknown method -> 400 via `@RestControllerAdvice`. |
| `GET /di/styles` | Three injection styles in one bean: constructor (final), field (`@Autowired`), optional setter (`@Autowired(required=false)` stays null with no bean). |
| `GET /di/scope/prototype` | Prototype-in-singleton trap: the constructor-injected `PricingTask` id is frozen; `ObjectProvider.getObject()` yields a fresh id per call. |
| `GET /di/cycle` | Circular dependencies (each in an isolated child context): constructor cycle fails fast; field cycle resolves via the 3-level cache; `@Lazy` breaks a constructor cycle with a deferred proxy. |
| `GET /di/graph` | Topological build order: `FoundationBean` -> `FrameBean` -> `RoofBean` are built leaf-first regardless of declaration order. |

## Layers
`payment` (domain + strategy impls + router) · `styles` (injection styles) · `scope` (prototype provider) ·
`graph` (build-order recorder) · `cycle` (circular-dependency probe) · `web` (thin REST + advice).
Constructor injection throughout; records for DTOs; enum for the fixed method set.
