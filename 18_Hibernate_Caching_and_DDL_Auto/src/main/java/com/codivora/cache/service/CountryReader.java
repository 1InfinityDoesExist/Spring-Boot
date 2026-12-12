package com.codivora.cache.service;

import com.codivora.cache.domain.Country;
import com.codivora.cache.repository.CountryRepository;
import com.codivora.cache.support.HibernateStats;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CountryReader {

  @PersistenceContext private EntityManager em;

  private final CountryRepository countries;
  private final HibernateStats stats;

  public CountryReader(CountryRepository countries, HibernateStats stats) {
    this.countries = countries;
    this.stats = stats;
  }

  @Transactional(readOnly = true)
  public Map<String, Object> firstLevelCacheTrace(long id) {
    long before = stats.prepared();
    Country first = em.find(Country.class, id);
    Country second = em.find(Country.class, id);
    long sql = stats.prepared() - before;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("sqlStatements", sql);
    body.put("sameInstance", first == second);
    body.put("country", first.getName());
    return body;
  }

  @Transactional(readOnly = true)
  public void loadInOwnTransaction(long id) {
    em.find(Country.class, id);
  }

  @Transactional(readOnly = true)
  public int runCachedQuery() {
    return countries.findAllCached().size();
  }
}
