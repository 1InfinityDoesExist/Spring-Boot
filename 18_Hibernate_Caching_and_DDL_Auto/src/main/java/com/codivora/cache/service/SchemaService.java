package com.codivora.cache.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class SchemaService {

  private final Environment environment;
  private final JdbcTemplate jdbc;

  public SchemaService(Environment environment, JdbcTemplate jdbc) {
    this.environment = environment;
    this.jdbc = jdbc;
  }

  public Map<String, Object> ddlAutoModes() {
    Map<String, Object> modes = new LinkedHashMap<>();
    modes.put("none", "Hibernate touches no schema");
    modes.put(
        "validate", "compare mapping vs schema; mismatch = refuse to start (the prod setting)");
    modes.put(
        "update", "add missing columns/tables, never drop; no review/history/rollback, drifts");
    modes.put("create", "drop then create at startup (data loss by design)");
    modes.put("create-drop", "create at startup, drop at shutdown (tests and throwaway demos)");

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("activeMode", environment.getProperty("spring.jpa.hibernate.ddl-auto", "default"));
    body.put("modes", modes);
    body.put(
        "productionVerdict",
        "validate + Flyway/Liquibase (versioned SQL in git, reviewed like code)");
    body.put(
        "whyNotUpdateInProd",
        List.of("no review", "no history", "no rollback", "environment drift"));
    return body;
  }

  public Map<String, Object> physicalColumns(String table) {
    List<String> columns =
        jdbc.queryForList(
            "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS"
                + " WHERE TABLE_NAME = ? ORDER BY ORDINAL_POSITION",
            String.class,
            table.toUpperCase());
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("table", table);
    body.put("physicalColumns", columns);
    body.put(
        "note",
        "default CamelCaseToUnderscoresNamingStrategy maps entity fields displayName -> display_name,"
            + " monthlyPrice -> monthly_price, trialDays -> trial_days");
    return body;
  }
}
