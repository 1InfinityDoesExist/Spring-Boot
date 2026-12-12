package com.codivora.lock.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Product {

  @Id private Long id;
  private String name;
  private int stock;
  @Version private long version;

  protected Product() {}

  public Product(Long id, String name, int stock) {
    this.id = id;
    this.name = name;
    this.stock = stock;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public int getStock() {
    return stock;
  }

  public long getVersion() {
    return version;
  }

  public void decrement() {
    this.stock--;
  }
}
