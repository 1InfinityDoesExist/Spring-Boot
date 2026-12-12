package com.codivora.intro.startup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class StartupPhaseInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

  private static final Logger log = LoggerFactory.getLogger(StartupPhaseInitializer.class);

  @Override
  public void initialize(ConfigurableApplicationContext context) {
    log.info("phase 4 - ApplicationContextInitializer: context created, beans not built yet");
  }
}
