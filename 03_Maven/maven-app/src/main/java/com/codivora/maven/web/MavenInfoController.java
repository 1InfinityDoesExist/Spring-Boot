package com.codivora.maven.web;

import com.codivora.maven.service.PricingService;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/maven")
public class MavenInfoController {

  private final PricingService pricingService;
  private final String buildGroup;
  private final String buildArtifact;
  private final String buildVersion;
  private final String buildJava;

  public MavenInfoController(
      PricingService pricingService,
      @Value("${app.build.group}") String buildGroup,
      @Value("${app.build.artifact}") String buildArtifact,
      @Value("${app.build.version}") String buildVersion,
      @Value("${app.build.java}") String buildJava) {
    this.pricingService = pricingService;
    this.buildGroup = buildGroup;
    this.buildArtifact = buildArtifact;
    this.buildVersion = buildVersion;
    this.buildJava = buildJava;
  }

  @GetMapping("/cross-module")
  public Map<String, Object> crossModule() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("servedBy", "maven-app");
    body.put("logicFrom", "maven-service (PricingService)");
    body.put("dataFrom", "maven-common (Catalog, backed by guava ImmutableList)");
    body.put("catalogSize", pricingService.catalogSize());
    body.put("firstSku", pricingService.firstSku());
    body.put("totalValue", pricingService.totalValue());
    body.put("note", "three reactor-built modules wired at runtime");
    return body;
  }

  @GetMapping("/scopes")
  public Map<String, Object> scopes() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put(
        "guava_compileTransitive_visible", classPresent("com.google.common.collect.ImmutableList"));
    body.put("h2_runtimeScope_visible", classPresent("org.h2.Driver"));
    body.put("junit_testScope_visible", classPresent("org.junit.jupiter.api.Test"));
    body.put(
        "note",
        "runtime classpath: compile+runtime deps are present, test deps are not - the scope rules, observable");
    return body;
  }

  @GetMapping("/build-info")
  public Map<String, String> buildInfo() {
    Map<String, String> body = new LinkedHashMap<>();
    body.put("groupId", buildGroup);
    body.put("artifactId", buildArtifact);
    body.put("version", buildVersion);
    body.put("javaVersion", buildJava);
    body.put("note", "values injected at build time by Maven resource filtering (@project...@)");
    return body;
  }

  private boolean classPresent(String fqcn) {
    try {
      Class.forName(fqcn);
      return true;
    } catch (ClassNotFoundException ex) {
      return false;
    }
  }
}
