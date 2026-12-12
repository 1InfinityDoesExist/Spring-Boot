package com.codivora.lock.inventory;

public record BuyOutcome(boolean sold, String detail) {

  public static BuyOutcome sold(String detail) {
    return new BuyOutcome(true, detail);
  }

  public static BuyOutcome rejected(String detail) {
    return new BuyOutcome(false, detail);
  }
}
