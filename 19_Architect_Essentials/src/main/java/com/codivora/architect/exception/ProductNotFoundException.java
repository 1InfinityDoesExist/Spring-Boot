package com.codivora.architect.exception;

public class ProductNotFoundException extends RuntimeException {
  public ProductNotFoundException(long id) {
    super("product not found: " + id);
  }
}
