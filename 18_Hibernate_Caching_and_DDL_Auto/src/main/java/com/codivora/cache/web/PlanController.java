package com.codivora.cache.web;

import com.codivora.cache.dto.PlanView;
import com.codivora.cache.service.PlanService;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/plans")
public class PlanController {

  private final PlanService plans;
  private final CacheManager cacheManager;

  public PlanController(PlanService plans, CacheManager cacheManager) {
    this.plans = plans;
    this.cacheManager = cacheManager;
  }

  @GetMapping("/{code}")
  public Map<String, Object> get(@PathVariable String code) {
    long start = System.currentTimeMillis();
    PlanView view = plans.findByCode(code);
    long millis = System.currentTimeMillis() - start;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("plan", view);
    body.put("millis", millis);
    body.put("totalDbReads", plans.dbReads());
    body.put("note", millis > 100 ? "MISS: ran the method + DB read" : "HIT: method skipped");
    return body;
  }

  @PostMapping("/{code}/refresh")
  public Map<String, Object> refresh(@PathVariable String code) {
    PlanView view = plans.refresh(code);
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("plan", view);
    body.put("totalDbReads", plans.dbReads());
    body.put("note", "@CachePut ran the method AND stored the fresh value (refresh-on-write)");
    return body;
  }

  @DeleteMapping("/{code}")
  public Map<String, Object> evict(@PathVariable String code) {
    plans.evict(code);
    return Map.of("evicted", code, "note", "@CacheEvict = delete-on-write; next read re-misses");
  }

  @DeleteMapping
  public Map<String, Object> evictAll() {
    plans.evictAll();
    return Map.of("evicted", "all", "note", "@CacheEvict(allEntries=true) nukes the region");
  }

  @GetMapping("/stats")
  public Map<String, Object> stats() {
    CaffeineCache cache = (CaffeineCache) cacheManager.getCache(PlanService.CACHE);
    CacheStats stats = cache.getNativeCache().stats();
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("hitCount", stats.hitCount());
    body.put("missCount", stats.missCount());
    body.put("hitRate", stats.hitRate());
    body.put("note", "a cache without a hit-ratio metric is a rumor, not an optimization");
    return body;
  }
}
