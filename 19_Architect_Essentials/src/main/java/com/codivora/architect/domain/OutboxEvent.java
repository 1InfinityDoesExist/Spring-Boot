package com.codivora.architect.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "outbox_events")
public class OutboxEvent {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String type;
  private Long aggregateId;
  private String payload;

  @Enumerated(EnumType.STRING)
  private OutboxStatus status;

  private Instant createdAt;

  protected OutboxEvent() {}

  public OutboxEvent(String type, Long aggregateId, String payload) {
    this.type = type;
    this.aggregateId = aggregateId;
    this.payload = payload;
    this.status = OutboxStatus.PENDING;
    this.createdAt = Instant.now();
  }

  public void markSent() {
    this.status = OutboxStatus.SENT;
  }

  public Long getId() {
    return id;
  }

  public String getType() {
    return type;
  }

  public Long getAggregateId() {
    return aggregateId;
  }

  public String getPayload() {
    return payload;
  }

  public OutboxStatus getStatus() {
    return status;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
