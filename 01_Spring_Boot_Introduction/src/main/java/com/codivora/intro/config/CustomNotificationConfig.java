package com.codivora.intro.config;

import com.codivora.intro.service.NotificationGateway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("custom")
public class CustomNotificationConfig {

  @Bean
  public NotificationGateway auditNotificationGateway() {
    return new AuditNotificationGateway();
  }
}
