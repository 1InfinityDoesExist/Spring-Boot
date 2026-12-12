package com.codivora.rings.controller;

import com.codivora.rings.annotation.CurrentUser;
import com.codivora.rings.annotation.RequiresRole;
import com.codivora.rings.service.OnionService;
import com.codivora.rings.service.QuoteService;
import com.codivora.rings.trace.TraceRecorder;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RingsController {

  private final OnionService onionService;
  private final QuoteService quoteService;
  private final TraceRecorder trace;

  public RingsController(
      OnionService onionService, QuoteService quoteService, TraceRecorder trace) {
    this.onionService = onionService;
    this.quoteService = quoteService;
    this.trace = trace;
  }

  @GetMapping("/onion")
  public Map<String, Object> onion(@CurrentUser String user, HttpServletRequest request) {
    onionService.execute();
    return Map.of(
        "cid",
        request.getAttribute("cid"),
        "user",
        user,
        "traceSoFar",
        trace.snapshot(),
        "note",
        "traceSoFar stops at the controller; GET /trace/last shows the full unwind");
  }

  @GetMapping("/admin")
  @RequiresRole("ADMIN")
  public Map<String, Object> admin(@CurrentUser String user) {
    return Map.of("access", "admin granted", "user", user);
  }

  @GetMapping("/me")
  public Map<String, Object> me(@CurrentUser String user) {
    return Map.of("user", user, "resolvedBy", "CurrentUserResolver from X-User header");
  }

  @GetMapping("/quote")
  public Map<String, Object> quote(@CurrentUser String user) {
    return Map.of("quote", quoteService.quote(user));
  }

  @GetMapping("/trace/last")
  public Map<String, Object> lastTrace() {
    return Map.of(
        "onionOrder",
        trace.lastCompleted(),
        "note",
        "full ring order of the previous tracked request, including the reverse unwind");
  }
}
