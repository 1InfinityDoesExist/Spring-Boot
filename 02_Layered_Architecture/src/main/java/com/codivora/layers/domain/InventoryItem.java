package com.codivora.layers.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory")
public class InventoryItem {

  @Id private String sku;

  @Column(nullable = false)
  private int available;

  protected InventoryItem() {}

  public InventoryItem(String sku, int available) {
    this.sku = sku;
    this.available = available;
  }

  public String getSku() {
    return sku;
  }

  public int getAvailable() {
    return available;
  }

  public void reserve(int quantity) {
    if (quantity > available) {
      throw new IllegalStateException("insufficient stock for " + sku);
    }
    available -= quantity;
  }
}
