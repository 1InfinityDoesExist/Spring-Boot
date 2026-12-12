package com.codivora.tx.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class InventoryItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(unique = true)
  private String sku;

  private int available;

  protected InventoryItem() {}

  public InventoryItem(String sku, int available) {
    this.sku = sku;
    this.available = available;
  }

  public Long getId() {
    return id;
  }

  public String getSku() {
    return sku;
  }

  public int getAvailable() {
    return available;
  }

  public void setAvailable(int available) {
    this.available = available;
  }
}
