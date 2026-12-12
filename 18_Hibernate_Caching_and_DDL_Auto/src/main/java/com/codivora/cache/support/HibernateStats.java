package com.codivora.cache.support;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

@Component
public class HibernateStats {

  private final SessionFactory sessionFactory;
  private final Statistics statistics;

  public HibernateStats(EntityManagerFactory entityManagerFactory) {
    this.sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    this.statistics = sessionFactory.getStatistics();
  }

  public long prepared() {
    return statistics.getPrepareStatementCount();
  }

  public long l2Hits() {
    return statistics.getSecondLevelCacheHitCount();
  }

  public long l2Misses() {
    return statistics.getSecondLevelCacheMissCount();
  }

  public long l2Puts() {
    return statistics.getSecondLevelCachePutCount();
  }

  public long queryCacheHits() {
    return statistics.getQueryCacheHitCount();
  }

  public long queryCacheMisses() {
    return statistics.getQueryCacheMissCount();
  }

  public void evictAll() {
    sessionFactory.getCache().evictAllRegions();
  }
}
