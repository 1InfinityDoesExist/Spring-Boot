package com.codivora.layers.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class OrderEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String orderRef;

  @Column(nullable = false)
  private Long customerId;

  @Column(nullable = false)
  private String item;

  @Column(nullable = false)
  private int quantity;

  @Column(nullable = false)
  private BigDecimal total;

  @Column(nullable = false)
  private BigDecimal internalCostPrice;

  protected OrderEntity() {}

  public OrderEntity(
      String orderRef,
      Long customerId,
      String item,
      int quantity,
      BigDecimal total,
      BigDecimal internalCostPrice) {
    this.orderRef = orderRef;
    this.customerId = customerId;
    this.item = item;
    this.quantity = quantity;
    this.total = total;
    this.internalCostPrice = internalCostPrice;
  }

  public Long getId() {
    return id;
  }

  public String getOrderRef() {
    return orderRef;
  }

  public Long getCustomerId() {
    return customerId;
  }

  public String getItem() {
    return item;
  }

  public int getQuantity() {
    return quantity;
  }

  public BigDecimal getTotal() {
    return total;
  }

  public BigDecimal getInternalCostPrice() {
    return internalCostPrice;
  }
}
