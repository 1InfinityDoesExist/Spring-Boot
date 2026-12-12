package com.codivora.config.audit;

import org.springframework.stereotype.Component;

@Component
public class UserAuditLogger implements AuditLogger {
  @Override
  public String name() {
    return "UserAuditLogger (defined by the app - wins)";
  }
}
