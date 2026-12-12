package com.codivora.intro.autoconfig;

import com.codivora.intro.service.NotificationGateway;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingNotificationGateway implements NotificationGateway {

  private static final Logger log = LoggerFactory.getLogger(LoggingNotificationGateway.class);

  private final String channel;

  public LoggingNotificationGateway(String channel) {
    this.channel = channel;
  }

  @Override
  public String channel() {
    return channel;
  }

  @Override
  public String send(String recipient, String message) {
    String id = UUID.randomUUID().toString();
    log.info("[{}] delivered '{}' to {} (id={})", channel, message, recipient, id);
    return id;
  }
}
