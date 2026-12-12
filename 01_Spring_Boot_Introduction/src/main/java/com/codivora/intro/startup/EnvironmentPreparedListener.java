package com.codivora.intro.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationEnvironmentPreparedEvent;
import org.springframework.context.ApplicationListener;

public class EnvironmentPreparedListener
    implements ApplicationListener<ApplicationEnvironmentPreparedEvent> {

  private static final Logger log = LoggerFactory.getLogger(EnvironmentPreparedListener.class);

  @Override
  public void onApplicationEvent(ApplicationEnvironmentPreparedEvent event) {
    String port = event.getEnvironment().getProperty("server.port", "8080");
    log.info(
        "phase 2 - environment prepared: properties and profiles loaded, server.port={}", port);
  }
}
