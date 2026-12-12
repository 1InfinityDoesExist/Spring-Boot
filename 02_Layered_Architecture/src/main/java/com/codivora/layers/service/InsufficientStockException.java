package com.codivora.layers.service;

public class InsufficientStockException extends RuntimeException {

  public InsufficientStockException(String sku) {
    super("Insufficient stock for sku " + sku);
  }
}
