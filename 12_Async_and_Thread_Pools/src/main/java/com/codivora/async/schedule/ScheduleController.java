package com.codivora.async.schedule;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/schedule")
public class ScheduleController {

  private final HeartbeatService service;

  public ScheduleController(HeartbeatService service) {
    this.service = service;
  }

  @GetMapping("/status")
  public Map<String, Object> status() {
    return Map.of(
        "ticks", service.ticks(),
        "lastThread", service.lastThread(),
        "lastAt", service.lastAt(),
        "verdict", "@Scheduled fires on the scheduler pool (single-threaded by default)");
  }
}
