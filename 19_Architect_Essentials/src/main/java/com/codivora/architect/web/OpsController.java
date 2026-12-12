package com.codivora.architect.web;

import com.codivora.architect.config.ShopProperties;
import com.codivora.architect.domain.OutboxEvent;
import com.codivora.architect.repository.OutboxRepository;
import com.codivora.architect.service.OutboxRelay;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ops")
public class OpsController {

  private final Environment environment;
  private final ShopProperties config;
  private final OutboxRepository outbox;
  private final OutboxRelay relay;

  public OpsController(
      Environment environment, ShopProperties config, OutboxRepository outbox, OutboxRelay relay) {
    this.environment = environment;
    this.config = config;
    this.outbox = outbox;
    this.relay = relay;
  }

  @GetMapping("/config")
  public Map<String, Object> config() {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("activeProfiles", List.of(environment.getActiveProfiles()));
    body.put("region", config.getRegion());
    body.put("currency", config.getCurrency());
    body.put("maxQuantityPerOrder", config.getMaxQuantityPerOrder());
    body.put("outboxRelayEnabled", config.isOutboxRelayEnabled());
    body.put(
        "note",
        "@ConfigurationProperties(prefix=shop) is @Validated (fail-fast); values come from the"
            + " active profile. Run with --spring.profiles.active=dev|prod to see them change");
    return body;
  }

  @GetMapping("/outbox")
  public Map<String, Object> outbox() {
    List<Map<String, Object>> events =
        outbox.findAll().stream()
            .map(
                (OutboxEvent e) -> {
                  Map<String, Object> row = new LinkedHashMap<>();
                  row.put("id", e.getId());
                  row.put("type", e.getType());
                  row.put("aggregateId", e.getAggregateId());
                  row.put("status", e.getStatus().name());
                  return row;
                })
            .toList();
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("events", events);
    body.put("publishedByRelay", relay.publishedCount());
    body.put(
        "note",
        "events are written in the SAME transaction as the order; a @Scheduled relay flips PENDING"
            + " -> SENT and 'publishes' (see logs). At-least-once, so consumers must be idempotent");
    return body;
  }
}
