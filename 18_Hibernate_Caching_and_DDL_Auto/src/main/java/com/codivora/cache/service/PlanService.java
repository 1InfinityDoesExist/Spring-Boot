package com.codivora.cache.service;

import com.codivora.cache.dto.PlanView;
import com.codivora.cache.repository.PlanRepository;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class PlanService {

  public static final String CACHE = "planViews";

  private final PlanRepository plans;
  private final AtomicInteger dbReads = new AtomicInteger();

  public PlanService(PlanRepository plans) {
    this.plans = plans;
  }

  @Cacheable(cacheNames = CACHE, key = "#code", sync = true)
  public PlanView findByCode(String code) {
    return loadFromDatabase(code);
  }

  @CachePut(cacheNames = CACHE, key = "#code")
  public PlanView refresh(String code) {
    return loadFromDatabase(code);
  }

  @CacheEvict(cacheNames = CACHE, key = "#code")
  public void evict(String code) {}

  @CacheEvict(cacheNames = CACHE, allEntries = true)
  public void evictAll() {}

  public int dbReads() {
    return dbReads.get();
  }

  private PlanView loadFromDatabase(String code) {
    dbReads.incrementAndGet();
    sleep(150);
    return plans
        .findByCode(code)
        .map(PlanView::from)
        .orElseThrow(() -> new NoSuchElementException("no plan: " + code));
  }

  private void sleep(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
