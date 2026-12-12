package com.codivora.intro.autoconfig;

import com.codivora.intro.service.NotificationGateway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(NotificationGateway.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "demo.notification", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(NotificationProperties.class)
public class NotificationAutoConfiguration {

  private static final Logger log = LoggerFactory.getLogger(NotificationAutoConfiguration.class);

  @Bean
  @ConditionalOnMissingBean(NotificationGateway.class)
  public NotificationGateway defaultNotificationGateway(NotificationProperties properties) {
    log.info("auto-config: no user NotificationGateway found, wiring the default one");
    return new LoggingNotificationGateway(properties.getDefaultChannel());
  }
}
