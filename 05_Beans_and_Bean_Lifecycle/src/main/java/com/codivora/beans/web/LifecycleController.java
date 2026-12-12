package com.codivora.beans.web;

import com.codivora.beans.lifecycle.LifecycleLog;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/beans")
public class LifecycleController {

  @GetMapping("/lifecycle")
  public Map<String, Object> lifecycle() {
    List<String> events = LifecycleLog.events();
    return Map.of(
        "note",
        "captured from a child context opened then closed at startup - full birth to death",
        "order",
        events);
  }
}
