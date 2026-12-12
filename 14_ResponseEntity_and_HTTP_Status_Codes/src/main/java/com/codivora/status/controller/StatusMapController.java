package com.codivora.status.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status-map")
public class StatusMapController {

  @GetMapping
  public Map<String, Object> statusMap() {
    return Map.of(
        "scenarios",
        List.of(
            Map.of("scenario", "resource created", "code", 201, "extra", "Location header"),
            Map.of("scenario", "read found", "code", 200, "extra", "ETag + Cache-Control"),
            Map.of(
                "scenario", "read unchanged (If-None-Match)", "code", 304, "extra", "empty body"),
            Map.of("scenario", "deleted / body-less success", "code", 204, "extra", "no body"),
            Map.of("scenario", "async accepted", "code", 202, "extra", "status URL"),
            Map.of("scenario", "malformed / bean-validation", "code", 400, "extra", "field errors"),
            Map.of("scenario", "unauthenticated", "code", 401, "extra", "WWW-Authenticate"),
            Map.of(
                "scenario", "authenticated but not allowed", "code", 403, "extra", "no re-login"),
            Map.of("scenario", "resource missing", "code", 404, "extra", "not here"),
            Map.of(
                "scenario",
                "state conflict (already shipped)",
                "code",
                409,
                "extra",
                "re-read state"),
            Map.of(
                "scenario",
                "valid but rule-violating (stock)",
                "code",
                422,
                "extra",
                "problem+json")),
        "fourWaysToSetResponse",
        List.of(
            Map.of("tool", "plain DTO", "when", "always 200, no headers vary"),
            Map.of("tool", "@ResponseStatus", "when", "a fixed non-200 (e.g. /quick -> 201)"),
            Map.of("tool", "ResponseEntity", "when", "status or headers vary per call"),
            Map.of("tool", "ProblemDetail", "when", "the error path (application/problem+json)")),
        "confusionPairs",
        List.of(
            "401 vs 403 = WHO vs WHETHER",
            "400 vs 422 = SYNTAX vs SEMANTICS",
            "409 vs 422 = STATE vs CONTENT",
            "200 vs 202 vs 204 = NOW vs LATER vs NOTHING"));
  }
}
