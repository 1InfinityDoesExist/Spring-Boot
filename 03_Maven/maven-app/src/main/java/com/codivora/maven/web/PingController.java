package com.codivora.maven.web;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {

  @GetMapping("/ping")
  public Map<String, String> ping() {
    return Map.of(
        "status", "up", "seeAlso", "/maven/cross-module, /maven/scopes, /maven/build-info");
  }
}
