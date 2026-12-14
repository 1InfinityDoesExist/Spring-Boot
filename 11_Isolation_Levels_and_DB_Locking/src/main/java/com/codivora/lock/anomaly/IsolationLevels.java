package com.codivora.lock.anomaly;

import java.sql.Connection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public final class IsolationLevels {

  private static final Map<String, Integer> BY_NAME =
      Map.of(
          "READ_UNCOMMITTED", Connection.TRANSACTION_READ_UNCOMMITTED,
          "READ_COMMITTED", Connection.TRANSACTION_READ_COMMITTED,
          "REPEATABLE_READ", Connection.TRANSACTION_REPEATABLE_READ,
          "SERIALIZABLE", Connection.TRANSACTION_SERIALIZABLE);

  private static final Map<Integer, String> BY_CONSTANT =
      BY_NAME.entrySet().stream()
          .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

  private IsolationLevels() {}

  public static int jdbcConstant(String name) {
    return Optional.ofNullable(BY_NAME.get(name.toUpperCase()))
        .orElseThrow(() -> new IllegalArgumentException("unknown isolation level: " + name));
  }

  public static String name(int jdbcConstant) {
    return Optional.ofNullable(BY_CONSTANT.get(jdbcConstant))
        .orElseGet(() -> "UNKNOWN(" + jdbcConstant + ")");
  }
}
