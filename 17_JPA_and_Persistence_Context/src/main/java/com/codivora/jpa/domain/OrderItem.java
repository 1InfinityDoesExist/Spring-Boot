package com.codivora.jpa.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private CustomerOrder order;

  private String sku;
  private int qty;
  private BigDecimal price;

  protected OrderItem() {}

  public OrderItem(String sku, int qty, BigDecimal price) {
    this.sku = sku;
    this.qty = qty;
    this.price = price;
  }

  public Long getId() {
    return id;
  }

  public CustomerOrder getOrder() {
    return order;
  }

  public void setOrder(CustomerOrder order) {
    this.order = order;
  }

  public String getSku() {
    return sku;
  }

  public int getQty() {
    return qty;
  }

  public BigDecimal getPrice() {
    return price;
  }
}
