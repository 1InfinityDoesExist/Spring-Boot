package com.codivora.intro.startup;

import com.codivora.intro.service.NotificationGateway;
import com.codivora.intro.service.PriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class StartupSummaryRunner implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(StartupSummaryRunner.class);

  private final PriceService priceService;
  private final NotificationGateway notificationGateway;

  public StartupSummaryRunner(PriceService priceService, NotificationGateway notificationGateway) {
    this.priceService = priceService;
    this.notificationGateway = notificationGateway;
  }

  @Override
  public void run(String... args) {
    log.info(
        "phase 6 - CommandLineRunner: context ready, catalogue size={}",
        priceService.findAll().size());
    log.info(
        "phase 6 - active NotificationGateway={} channel={}",
        notificationGateway.getClass().getSimpleName(),
        notificationGateway.channel());
    log.info("try: curl http://localhost:8080/intro/pillars  and  /actuator/conditions");
  }
}
