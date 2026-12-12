package com.codivora.tx.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.Instant;

@Entity
public class AuditEntry {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String event;
  private Instant at;

  protected AuditEntry() {}

  public AuditEntry(String event) {
    this.event = event;
    this.at = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public String getEvent() {
    return event;
  }

  public Instant getAt() {
    return at;
  }
}
