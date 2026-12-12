package com.codivora.intro.config;

import com.codivora.intro.service.NotificationGateway;
import java.util.ArrayList;
import java.util.List;

public class AuditNotificationGateway implements NotificationGateway {

  private final List<String> log = new ArrayList<>();

  @Override
  public String channel() {
    return "AUDIT";
  }

  @Override
  public String send(String recipient, String message) {
    String id = "audit-" + (log.size() + 1);
    log.add(id + " -> " + recipient + " : " + message);
    return id;
  }
}
