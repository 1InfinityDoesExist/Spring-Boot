package com.codivora.tx.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_order")
public class CustomerOrder {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String item;
  private int quantity;
  private String status;

  protected CustomerOrder() {}

  public CustomerOrder(String item, int quantity, String status) {
    this.item = item;
    this.quantity = quantity;
    this.status = status;
  }

  public Long getId() {
    return id;
  }

  public String getItem() {
    return item;
  }

  public int getQuantity() {
    return quantity;
  }

  public String getStatus() {
    return status;
  }
}
