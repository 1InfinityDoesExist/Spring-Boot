package com.codivora.lock.deadlock;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Wallet {

  @Id private Long id;
  private int balance;

  protected Wallet() {}

  public Wallet(Long id, int balance) {
    this.id = id;
    this.balance = balance;
  }

  public Long getId() {
    return id;
  }

  public int getBalance() {
    return balance;
  }

  public void credit(int amount) {
    this.balance += amount;
  }

  public void debit(int amount) {
    this.balance -= amount;
  }
}
