package com.codivora.jpa.support;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

@Component
public class StatementCounter {

  private final Statistics statistics;

  public StatementCounter(EntityManagerFactory entityManagerFactory) {
    this.statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
  }

  public long prepared() {
    return statistics.getPrepareStatementCount();
  }

  public long entityUpdates() {
    return statistics.getEntityUpdateCount();
  }

  public long entityInserts() {
    return statistics.getEntityInsertCount();
  }
}
