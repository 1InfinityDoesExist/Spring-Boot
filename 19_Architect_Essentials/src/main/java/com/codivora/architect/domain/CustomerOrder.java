package com.codivora.architect.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class CustomerOrder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long productId;
  private int quantity;
  private BigDecimal total;

  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  protected CustomerOrder() {}

  public CustomerOrder(Long productId, int quantity, BigDecimal total, OrderStatus status) {
    this.productId = productId;
    this.quantity = quantity;
    this.total = total;
    this.status = status;
  }

  public Long getId() {
    return id;
  }

  public Long getProductId() {
    return productId;
  }

  public int getQuantity() {
    return quantity;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public OrderStatus getStatus() {
    return status;
  }
}
