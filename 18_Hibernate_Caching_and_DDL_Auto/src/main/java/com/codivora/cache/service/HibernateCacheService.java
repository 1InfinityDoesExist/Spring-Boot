package com.codivora.cache.service;

import com.codivora.cache.support.HibernateStats;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class HibernateCacheService {

  private final CountryReader countryReader;
  private final HibernateStats stats;

  public HibernateCacheService(CountryReader countryReader, HibernateStats stats) {
    this.countryReader = countryReader;
    this.stats = stats;
  }

  public Map<String, Object> firstLevelCache(long id) {
    stats.evictAll();
    Map<String, Object> body = countryReader.firstLevelCacheTrace(id);
    body.put(
        "note",
        "one transaction: two em.find(id) served the SAME instance with ONE SELECT — L1 identity"
            + " map, always on");
    return body;
  }

  public Map<String, Object> secondLevelCache(long id) {
    stats.evictAll();
    long missBefore = stats.l2Misses();
    long hitBefore = stats.l2Hits();
    long putBefore = stats.l2Puts();

    long sqlStart = stats.prepared();
    countryReader.loadInOwnTransaction(id);
    long sqlAfterFirst = stats.prepared();
    countryReader.loadInOwnTransaction(id);
    long sqlAfterSecond = stats.prepared();

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("firstTransactionSql", sqlAfterFirst - sqlStart);
    body.put("secondTransactionSql", sqlAfterSecond - sqlAfterFirst);
    body.put("l2Misses", stats.l2Misses() - missBefore);
    body.put("l2Hits", stats.l2Hits() - hitBefore);
    body.put("l2Puts", stats.l2Puts() - putBefore);
    body.put(
        "note",
        "two SEPARATE transactions: tx1 missed L2 and ran the SELECT, tx2 hit the shared L2 with"
            + " zero SQL — @Cache entity state survives across transactions");
    return body;
  }

  public Map<String, Object> queryCache() {
    stats.evictAll();
    long missBefore = stats.queryCacheMisses();
    long hitBefore = stats.queryCacheHits();

    long sqlStart = stats.prepared();
    int firstCount = countryReader.runCachedQuery();
    long sqlAfterFirst = stats.prepared();
    int secondCount = countryReader.runCachedQuery();
    long sqlAfterSecond = stats.prepared();

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("rows", firstCount);
    body.put("secondRunRows", secondCount);
    body.put("firstRunSql", sqlAfterFirst - sqlStart);
    body.put("secondRunSql", sqlAfterSecond - sqlAfterFirst);
    body.put("queryCacheMisses", stats.queryCacheMisses() - missBefore);
    body.put("queryCacheHits", stats.queryCacheHits() - hitBefore);
    body.put(
        "note",
        "the query cache stores the RESULT-ID LIST; run 2 reuses it and pulls entities from L2 —"
            + " zero SQL. Any write to the table would discard the cached list");
    return body;
  }
}
