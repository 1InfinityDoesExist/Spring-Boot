package com.codivora.intro.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

  @GetMapping("/hello")
  public Map<String, String> hello() {
    return Map.of(
        "message", "Spring Boot is running",
        "tryAlso", "/actuator/health - Actuator auto-configured from one dependency");
  }
}
