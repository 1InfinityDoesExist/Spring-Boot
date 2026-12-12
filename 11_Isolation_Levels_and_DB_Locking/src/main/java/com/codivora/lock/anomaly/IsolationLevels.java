package com.codivora.lock.anomaly;

import java.sql.Connection;
import java.util.Map;

public final class IsolationLevels {

  private static final Map<String, Integer> BY_NAME =
      Map.of(
          "READ_UNCOMMITTED", Connection.TRANSACTION_READ_UNCOMMITTED,
          "READ_COMMITTED", Connection.TRANSACTION_READ_COMMITTED,
          "REPEATABLE_READ", Connection.TRANSACTION_REPEATABLE_READ,
          "SERIALIZABLE", Connection.TRANSACTION_SERIALIZABLE);

  private IsolationLevels() {}

  public static int jdbcConstant(String name) {
    Integer level = BY_NAME.get(name.toUpperCase());
    if (level == null) {
      throw new IllegalArgumentException("unknown isolation level: " + name);
    }
    return level;
  }

  public static String name(int jdbcConstant) {
    return switch (jdbcConstant) {
      case Connection.TRANSACTION_READ_UNCOMMITTED -> "READ_UNCOMMITTED";
      case Connection.TRANSACTION_READ_COMMITTED -> "READ_COMMITTED";
      case Connection.TRANSACTION_REPEATABLE_READ -> "REPEATABLE_READ";
      case Connection.TRANSACTION_SERIALIZABLE -> "SERIALIZABLE";
      default -> "UNKNOWN(" + jdbcConstant + ")";
    };
  }
}
