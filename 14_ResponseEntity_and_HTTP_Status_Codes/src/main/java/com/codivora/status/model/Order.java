package com.codivora.status.model;

public class Order {

  private final long id;
  private String customer;
  private String product;
  private int quantity;
  private OrderStatus status;
  private long version;

  public Order(long id, String customer, String product, int quantity, OrderStatus status) {
    this.id = id;
    this.customer = customer;
    this.product = product;
    this.quantity = quantity;
    this.status = status;
    this.version = 1;
  }

  public void replaceWith(String customer, String product, int quantity, OrderStatus status) {
    this.customer = customer;
    this.product = product;
    this.quantity = quantity;
    this.status = status;
    this.version++;
  }

  public void cancel() {
    this.status = OrderStatus.CANCELLED;
    this.version++;
  }

  public long getId() {
    return id;
  }

  public String getCustomer() {
    return customer;
  }

  public String getProduct() {
    return product;
  }

  public int getQuantity() {
    return quantity;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public long getVersion() {
    return version;
  }
}
