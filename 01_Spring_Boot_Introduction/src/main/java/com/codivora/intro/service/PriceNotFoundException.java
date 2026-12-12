package com.codivora.intro.service;

public class PriceNotFoundException extends RuntimeException {

  public PriceNotFoundException(String sku) {
    super("No price found for sku " + sku);
  }
}
