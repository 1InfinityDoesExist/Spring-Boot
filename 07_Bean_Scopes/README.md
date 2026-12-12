# SB-07 · Bean Scopes — Deep Demo

A Spring Boot app (port 8087) that makes every scope mechanism observable via curl.

## Run
```
mvn spring-boot:run
./curl.sh
```

## What each endpoint proves
| Endpoint | Mechanism |
|---|---|
| `GET /scopes/singleton` | One instance per context: `instanceId` is identical across calls; a thread-safe `AtomicLong` counter is the safe way to hold state on a singleton. |
| `GET /scopes/prototype-in-singleton` | The frozen-prototype trap and its three fixes: `frozen` (direct field) repeats one id forever; `provider` (`ObjectProvider.getObject()`), `lookup` (`@Lookup` method), and `proxy` (scoped proxy) each yield a fresh id per call. |
| `GET /scopes/request` | Request scope via `proxyMode=TARGET_CLASS`: two singleton collaborators (inbound + outbound) see the SAME id within one request; a second request produces a DIFFERENT id. |
| `GET /scopes/proxy` | Reveals the injected beans are CGLIB scoped proxies (`...$$SpringCGLIB$$0`), not the raw classes. |
| `POST /scopes/session/items?item=X` / `GET /scopes/session` | Session scope: the cart accumulates within one HTTP session (cookie jar); a new session gets a fresh empty cart. |
| `GET /scopes/custom` | A custom scope registered via `CustomScopeConfigurer` (Spring's `SimpleThreadScope`, name `thread`): one instance per worker thread — same id within a thread, different across threads. |

## Layers / packages
`singleton` · `prototype` (task contexts + four consumers: frozen/provider/lookup/proxy) ·
`request` (correlation context + two collaborators) · `session` (cart) ·
`custom` (thread-scoped context + probe) · `config` (custom scope registration) · `web` (thin REST).
Constructor injection throughout; records for DTOs.
