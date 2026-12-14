package com.codivora.architect.service;

import com.codivora.architect.config.ShopProperties;
import com.codivora.architect.domain.OutboxEvent;
import com.codivora.architect.domain.OutboxStatus;
import com.codivora.architect.repository.OutboxRepository;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OutboxRelay {

  private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

  private final OutboxRepository outbox;
  private final ShopProperties config;
  private final AtomicInteger published = new AtomicInteger();

  public OutboxRelay(OutboxRepository outbox, ShopProperties config) {
    this.outbox = outbox;
    this.config = config;
  }

  @Scheduled(fixedDelay = 2000)
  @Transactional
  public void relay() {
    if (!config.isOutboxRelayEnabled()) {
      return;
    }
    List<OutboxEvent> pending = outbox.findByStatusOrderByCreatedAt(OutboxStatus.PENDING);
    pending.forEach(
        event -> {
          log.info(
              "publishing outbox event id={} type={} aggregateId={} payload={}",
              event.getId(),
              event.getType(),
              event.getAggregateId(),
              event.getPayload());
          event.markSent();
          published.incrementAndGet();
        });
  }

  public int publishedCount() {
    return published.get();
  }
}
