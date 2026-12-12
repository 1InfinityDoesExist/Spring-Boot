package com.codivora.intro.web;

import com.codivora.intro.IntroApplication;
import com.codivora.intro.autoconfig.LoggingNotificationGateway;
import com.codivora.intro.service.NotificationGateway;
import java.lang.annotation.Annotation;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/intro")
public class IntroDiagnosticsController {

  private final ApplicationContext context;
  private final NotificationGateway notificationGateway;
  private final String greeting;

  public IntroDiagnosticsController(
      ApplicationContext context,
      NotificationGateway notificationGateway,
      @Value("${demo.greeting:Hello from Spring Boot}") String greeting) {
    this.context = context;
    this.notificationGateway = notificationGateway;
    this.greeting = greeting;
  }

  @GetMapping("/pillars")
  public Map<String, String> pillars() {
    return Map.of(
        "autoConfiguration", "classpath-driven conditional beans (user config wins)",
        "starters", "one dependency pulls a curated, version-aligned set via the parent BOM",
        "embeddedServer", "Tomcat lives inside the fat JAR so java -jar IS the deployment",
        "greeting", greeting);
  }

  @GetMapping("/app-annotations")
  public Map<String, Object> appAnnotations() {
    SpringBootApplication meta = IntroApplication.class.getAnnotation(SpringBootApplication.class);
    List<String> composed =
        Arrays.stream(SpringBootApplication.class.getAnnotations())
            .map(Annotation::annotationType)
            .map(Class::getSimpleName)
            .toList();
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("present", meta != null);
    body.put("decomposesInto", composed);
    body.put(
        "note",
        "@SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan");
    return body;
  }

  @GetMapping("/startup-phases")
  public List<String> startupPhases() {
    return List.of(
        "1 create SpringApplication (deduce servlet app, load listeners)",
        "2 prepare environment (properties, profiles, args)",
        "3 create ApplicationContext",
        "4 run ApplicationContextInitializers (beans not built yet)",
        "5 refresh (auto-config + your @Components built, Tomcat started)",
        "6 call runners then publish ApplicationReadyEvent");
  }

  @GetMapping("/notification-gateway")
  public Map<String, Object> notificationGateway() {
    boolean autoConfigured = notificationGateway instanceof LoggingNotificationGateway;
    return Map.of(
        "implementation",
        notificationGateway.getClass().getSimpleName(),
        "channel",
        notificationGateway.channel(),
        "autoConfigured",
        autoConfigured,
        "note",
        autoConfigured
            ? "default from NotificationAutoConfiguration (@ConditionalOnMissingBean)"
            : "user bean present, auto-config backed off (run with --spring.profiles.active=custom)");
  }

  @GetMapping("/bean-count")
  public Map<String, Object> beanCount() {
    return Map.of(
        "totalBeans",
        context.getBeanDefinitionCount(),
        "note",
        "most of these were auto-configured, not written by you");
  }
}
