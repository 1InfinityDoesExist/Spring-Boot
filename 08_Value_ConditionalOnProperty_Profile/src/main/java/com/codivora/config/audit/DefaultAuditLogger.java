package com.codivora.config.audit;

public class DefaultAuditLogger implements AuditLogger {
  @Override
  public String name() {
    return "DefaultAuditLogger (auto-config fallback - backs off when a user bean exists)";
  }
}
