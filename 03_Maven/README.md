# SB-03 · Maven — Multi-Module Demo

A real 3-module Maven reactor (Spring Boot 3.5.4 / Java 21) that makes the chapter's mechanisms
observable, not just described. The single-file demo was replaced by a reactor because the deepened
PDF now teaches multi-module builds and the reactor's topological sort (sections 12-13), which one
module cannot show. The original single-module version is backed up under
`/tmp/cv/code_backup/09_Spring/03_Maven`.

## Modules

```
sb03-maven-demo   (aggregator, packaging=pom, parent = spring-boot-starter-parent)
├── maven-common  (pure library jar; uses guava ImmutableList; depends on nothing)
├── maven-service (depends on maven-common + spring-context; @Service business logic)
└── maven-app     (Spring Boot web app; depends on maven-service; spring-boot-maven-plugin repackage)
```

## Chapter mechanisms and where each is proven

| Mechanism (PDF section) | Where |
| --- | --- |
| Coordinates + parent inheritance / effective-pom (§3) | modules declare starters/guava/spring-context with NO version — the parent BOM supplies them. `mvn help:effective-pom` |
| Lifecycle, cumulative phases (§4-5) | `mvn package` runs validate -> compile -> test -> package; the boot plugin's `repackage` binds to `package` |
| Transitive tree (§6) | `mvn dependency:tree` — one declared `spring-boot-starter-web` pulls tomcat/jackson/spring-webmvc |
| dependencyManagement vs dependencies + BOM (§7) | aggregator's `<dependencyManagement>` pins the internal modules + guava `33.3.1-jre` without adding them |
| **Scopes, observable at runtime (§8)** | `GET /maven/scopes` -> guava (compile transitive) visible, h2 (runtime) visible, junit (test) NOT visible |
| Parent POM / resource filtering default (§10) | `GET /maven/build-info` -> coordinates injected at build time via `@project...@` filtering |
| Plugins, goals, phase binding (§11, §15) | `spring-boot-maven-plugin:repackage` at `package` builds the fat jar |
| **Fat-jar anatomy (§11)** | `unzip -p ...jar META-INF/MANIFEST.MF` -> `Main-Class: JarLauncher`, `Start-Class: com.codivora.maven.MavenApplication`; nested module jars in `BOOT-INF/lib/` |
| **Multi-module + reactor topological sort (§12-13)** | `<modules>` list order is app, service, common; the reactor builds **common -> service -> app** by real dependencies |
| Repositories / local-first (§9) | `mvn -o` builds fully offline once `~/.m2` is warm |

## The reactor proof

`<modules>` deliberately lists `maven-app`, `maven-service`, `maven-common` (reverse of the real
dependency order). Building prints:

```
Reactor Build Order:
  sb03-maven-common   [2/4]
  sb03-maven-service  [3/4]
  sb03-maven-app      [4/4]
```

The reactor ignored the written order and topologically sorted by dependencies.

## Cross-module runtime proof

`GET /maven/cross-module` returns a catalog served by `maven-app` -> `PricingService` (maven-service)
-> `Catalog` (maven-common, backed by a guava `ImmutableList`) — three reactor-built modules wired
in one running JVM.

## Run

```
mvn -o compile                              # compiles the whole reactor offline (shows build order)
mvn test                                    # surefire runs unit tests in the test phase
mvn -o install -DskipTests                  # builds all modules + the fat jar, installs to ~/.m2
java -jar maven-app/target/sb03-maven-app-1.0.0.jar   # runs the self-contained fat jar on :8083
./curl.sh
mvn dependency:tree                         # inspect the transitive graph
mvn help:effective-pom | head -60           # the pom after inheritance merges
```

PDF chapter: `../03_Maven.pdf`
