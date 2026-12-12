package com.codivora.async.pool;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/pool")
public class PoolController {

  private final PoolSaturationService service;

  public PoolController(PoolSaturationService service) {
    this.service = service;
  }

  @PostMapping("/saturate/{pool}")
  public SaturationResult saturate(
      @PathVariable String pool, @RequestParam(defaultValue = "12") int tasks) {
    return service.saturate(pool, tasks);
  }
}
