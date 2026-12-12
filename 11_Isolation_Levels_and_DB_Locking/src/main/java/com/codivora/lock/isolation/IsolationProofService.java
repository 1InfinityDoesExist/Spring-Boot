package com.codivora.lock.isolation;

import com.codivora.lock.anomaly.IsolationLevels;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IsolationProofService {

  private final JdbcTemplate jdbcTemplate;

  public IsolationProofService(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  @Transactional(isolation = Isolation.READ_COMMITTED)
  public String readCommitted() {
    return liveConnectionLevel();
  }

  @Transactional(isolation = Isolation.REPEATABLE_READ)
  public String repeatableRead() {
    return liveConnectionLevel();
  }

  @Transactional(isolation = Isolation.SERIALIZABLE)
  public String serializable() {
    return liveConnectionLevel();
  }

  private String liveConnectionLevel() {
    Integer level =
        jdbcTemplate.execute(
            (ConnectionCallback<Integer>) connection -> connection.getTransactionIsolation());
    return IsolationLevels.name(level == null ? -1 : level);
  }
}
