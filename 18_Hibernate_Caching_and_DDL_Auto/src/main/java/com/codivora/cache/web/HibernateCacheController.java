package com.codivora.cache.web;

import com.codivora.cache.service.HibernateCacheService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cache")
public class HibernateCacheController {

  private final HibernateCacheService service;

  public HibernateCacheController(HibernateCacheService service) {
    this.service = service;
  }

  @GetMapping("/l1/{id}")
  public Map<String, Object> firstLevel(@PathVariable long id) {
    return service.firstLevelCache(id);
  }

  @GetMapping("/l2/{id}")
  public Map<String, Object> secondLevel(@PathVariable long id) {
    return service.secondLevelCache(id);
  }

  @GetMapping("/query-cache")
  public Map<String, Object> queryCache() {
    return service.queryCache();
  }
}
