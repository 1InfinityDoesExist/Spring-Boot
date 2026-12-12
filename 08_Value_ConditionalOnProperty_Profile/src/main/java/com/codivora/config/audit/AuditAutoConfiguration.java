package com.codivora.config.audit;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class AuditAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(AuditLogger.class)
  public AuditLogger defaultAuditLogger() {
    return new DefaultAuditLogger();
  }
}
