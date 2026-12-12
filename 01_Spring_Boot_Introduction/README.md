# SB-01 · Spring Boot Introduction — Demo

A runnable Spring Boot 3.5.4 / Java 21 app that demonstrates every mechanism from the
chapter: the three pillars, `@SpringBootApplication` decomposition, the `@Conditional`
back-off contract, the six startup phases, externalized config + profiles, and Actuator.

## What it demonstrates

| Chapter mechanism | Where to see it |
| --- | --- |
| Three pillars (auto-config / starters / embedded server) | `GET /intro/pillars` |
| `@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan` | `GET /intro/app-annotations` (reflects the meta-annotations at runtime) |
| `SpringApplication.run()` six phases | console logs `phase 2/4/6` from `startup/*` (initializer, env listener, runners, ready event) |
| Custom auto-configuration + `@ConditionalOnClass/OnWebApplication/OnProperty` | `autoconfig/NotificationAutoConfiguration`, registered in `META-INF/spring/...AutoConfiguration.imports` |
| Back-off contract (`@ConditionalOnMissingBean`) | `GET /intro/notification-gateway` under default vs `custom` profile |
| Conditions evaluation report (no `--debug` needed) | `GET /actuator/conditions` |
| Beans wired for free | `GET /intro/bean-count` (~300 beans, almost none written by you) |
| Externalized config + `@ConfigurationProperties` | `demo.notification.*` bound in `NotificationProperties`; `demo.greeting` via `@Value` |
| Profiles reconfigure the same artifact | `application-custom.properties` |
| Industry-standard REST layering | `PriceController` -> `PriceService` -> `PriceServiceImpl`, DTO records, `@Valid`, `@RestControllerAdvice` |
| Actuator | `/actuator/health`, `/actuator/info`, `/actuator/env`, `/actuator/metrics`, `/actuator/beans` |
| "Boot IS Spring" | `PriceServiceImpl` is a plain `@Service` — identical with or without Boot |

## Run

```
mvn spring-boot:run            # default profile: auto-config supplies the NotificationGateway
mvn spring-boot:run -Dspring-boot.run.profiles=custom   # user bean wins, auto-config backs off
mvn spring-boot:run -Dspring-boot.run.arguments=--debug # print the conditions report to the console
```

Then run `./curl.sh`. Compile only: `mvn -q -o compile`.

## The back-off proof (the interview core)

- Default profile → `GET /intro/notification-gateway` returns `LoggingNotificationGateway`,
  `autoConfigured=true`. `/actuator/conditions` lists `NotificationAutoConfiguration#defaultNotificationGateway`
  under positive matches.
- `custom` profile defines a user `NotificationGateway` bean → the same endpoint now returns
  `AuditNotificationGateway`, `autoConfigured=false`, and `/actuator/conditions` moves the bean to
  negative matches with reason `OnBeanCondition`. Boot added a default, then stepped aside.

PDF chapter: `../01_Spring_Boot_Introduction.pdf`
