# SB-05 · Beans & Bean Lifecycle — Demo

A runnable Spring Boot 3.5.4 / Java 21 app that makes every mechanism from the chapter observable:
the complete ordered callback chain (birth to death), BeanPostProcessor vs BeanFactoryPostProcessor,
FactoryBean, `@Configuration` proxying, and singleton-vs-prototype scope.

## The full lifecycle recital — `GET /beans/lifecycle`

A `CommandLineRunner` opens a child `AnnotationConfigApplicationContext` and closes it at startup, so
the whole cradle-to-grave sequence is captured in order (no need to kill the process to see destroy):

```
0  BeanFactoryPostProcessor   (metadata phase: edits definitions BEFORE any instance)
   dependency constructors    (dependencies built first, in dependency order)
1  INSTANTIATE                constructor runs - field-injected dep is NULL here
2  POPULATE                   field injection happens (proved by step 5a)
3a BeanNameAware -> 3b BeanClassLoaderAware -> 3c BeanFactoryAware -> 3d ApplicationContextAware
4  BeanPostProcessor.postProcessBeforeInitialization
5a @PostConstruct   -> 5b InitializingBean.afterPropertiesSet() -> 5c custom init-method
6  BeanPostProcessor.postProcessAfterInitialization   <-- the PROXY moment (@Transactional/@Async/AOP)
7  READY
8a @PreDestroy      -> 8b DisposableBean.destroy()    -> 8c custom destroy-method   (singletons only)
```

Two ordering facts the chapter grades: within init, `@PostConstruct` -> `afterPropertiesSet` ->
init-method; on shutdown, `@PreDestroy` -> `destroy()` -> destroy-method (annotation, then interface,
then custom, on both ends). Step 5a confirms the field dependency is `NULL` in the constructor but
`INJECTED` by `@PostConstruct`.

## The other mechanisms

| Endpoint | Shows |
| --- | --- |
| `GET /beans/factory-bean` | `FactoryBean`: `getBean("paymentClient")` returns the **product** (`PaymentClient`); `getBean("&paymentClient")` returns the **factory** (`PaymentClientFactory`) - the `&` trick |
| `GET /beans/config-proxy` | `@Configuration(proxyBeanMethods=true)`: `gearbox()` calling `serialNumber()` returns the one singleton (`sameSingleton=true`, only one `SerialNumber` ever created) |
| `GET /beans/scopes` | singleton = one shared instance; prototype = a fresh instance per lookup (`ObjectProvider`), and prototypes get no `@PreDestroy` |
| `GET /beans/container` | `ApplicationContext = BeanFactory + eager singletons + events + config` |

## `@Component` vs `@Bean`

- `@Component` when you own the class: `SingletonCounter`, `PrototypeCounter`, `PaymentClientFactory`.
- `@Bean` factory methods when you assemble the object: `AssemblyConfig`, `RecitalConfig`.

## BeanPostProcessor vs BeanFactoryPostProcessor (recipe vs dish)

`RecitalBeanFactoryPostProcessor` fires first (step 0, editing definitions before any object exists);
`RecitalBeanPostProcessor` fires around init (steps 4 and 6, seeing the instantiated bean and able to
wrap it in a proxy). All BFPPs finish before any BPP runs.

## Run

```
mvn spring-boot:run     # port 8085; the recital prints to the console at startup
./curl.sh
mvn -q -o compile       # offline compile
```

PDF chapter: `../05_Beans_and_Bean_Lifecycle.pdf`
