package com.codivora.status.controller;

import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/secure")
public class SecureController {

  @GetMapping("/whoami")
  public ResponseEntity<Map<String, Object>> whoami(
      @RequestHeader(value = "X-Token", required = false) String token,
      @RequestHeader(value = "X-Role", required = false) String role) {
    if (token == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .header(HttpHeaders.WWW_AUTHENTICATE, "Bearer")
          .body(Map.of("error", "UNAUTHENTICATED", "hint", "401: who are you? send X-Token"));
    }
    if (!"ADMIN".equals(role)) {
      return ResponseEntity.status(HttpStatus.FORBIDDEN)
          .body(
              Map.of(
                  "error", "FORBIDDEN", "hint", "403: known, but not allowed (login won't help)"));
    }
    return ResponseEntity.ok(Map.of("user", token, "role", role, "access", "granted"));
  }
}
