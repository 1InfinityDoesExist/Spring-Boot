# SB-04 · Spring MVC & REST Annotations — Demo

A runnable Spring Boot 3.5.4 / Java 21 product API that walks the DispatcherServlet pipeline and
turns every annotation and every HTTP status from the chapter into a reproducible curl. Layered
`web -> service -> model/dto`, constructor injection, `@RestControllerAdvice`.

## The pipeline, and where each stage shows up

| Stage (PDF §2, §7) | Mechanism | Failure status shown |
| --- | --- | --- |
| Servlet filter (outermost) | `CorrelationIdFilter` adds `X-Correlation-Id` to every response | - |
| Handler mapping | `@RequestMapping` class prefix + `@GetMapping`/`@PostMapping`/... | 404 (no route), 405 (wrong verb) |
| Interceptor | `RequestTimingInterceptor` logs `preHandle`/`afterCompletion` | - |
| Argument resolution | `@PathVariable`, `@RequestParam`, `@RequestBody`+`@Valid`, `@RequestHeader`, `@CookieValue` | 400 (validation / bad JSON / bad conversion), 415 (consumes) |
| Handler | thin controller -> service | - |
| Return handling | `HttpMessageConverter` + content negotiation (JSON/XML) | 406 (Accept not producible) |
| Advice | `@RestControllerAdvice` maps each exception to a status + a `stage` label | all of the above |

## Binding annotations (identity in path, options in query, payload in body, metadata in headers)

- `@PathVariable` -> `GET /api/products/1`
- `@RequestParam` (defaultValue, required=false) -> `GET /api/products?page=0&size=2&category=ELECTRONICS`
- `@RequestParam` with `params="q"` narrowing -> `GET /api/products?q=novel`
- `@RequestBody` + `@Valid` -> `POST /api/products`
- `@RequestHeader` -> `X-Tenant`, `Accept-Language`
- `@CookieValue` -> `GET /api/products/whoami` with a `session` cookie

## Status line control

- `ResponseEntity` (dynamic): `POST /api/products` -> 201 + `Location`; `DELETE` -> 204.
- `@ResponseStatus` (fixed): `POST /api/products/quick` -> 201.
- plain DTO -> 200.

## Content negotiation (one handler, many representations)

`GET /api/products/1` `produces` JSON and XML:
- `Accept: application/json` -> JSON
- `Accept: application/xml` -> XML (jackson-dataformat-xml)
- `Accept: text/csv` -> 406 Not Acceptable

## The status-per-stage map (each error names its stage)

| curl | status | stage in the body |
| --- | --- | --- |
| `GET /api/products/999` | 404 | handling |
| `PATCH /api/products/1` | 405 | mapping: verb |
| `POST` invalid body | 400 | binding: validation (@Valid) |
| `POST` malformed JSON | 400 | binding: body parse |
| `GET /api/products/abc` | 400 | binding: path/param conversion |
| `POST` with `Content-Type: text/plain` | 415 | binding: Content-Type (consumes) |
| `GET` with `Accept: text/csv` | 406 | conversion: Accept (produces) |

## A note on interceptors and `@ResponseBody`

`RequestTimingInterceptor` records timing in the log rather than a response header: for
`@RestController` methods the body is written during handler invocation, so headers set in
`afterCompletion` would be too late (the response is already committed). Filters run before that,
which is why `X-Correlation-Id` (set in the filter) does appear on every response.

## Run

```
mvn spring-boot:run     # port 8084
./curl.sh
mvn -q -o compile       # offline compile
mvn test                # @WebMvcTest slice: JSON shape, 404, 400 - service mocked
```

PDF chapter: `../04_Spring_MVC_and_REST_Annotations.pdf`
