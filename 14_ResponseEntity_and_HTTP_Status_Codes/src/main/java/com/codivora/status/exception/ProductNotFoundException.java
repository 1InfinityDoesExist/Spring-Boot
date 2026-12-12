package com.codivora.status.exception;

public class ProductNotFoundException extends RuntimeException {

  public ProductNotFoundException(String product) {
    super("product '" + product + "' does not exist in the catalog");
  }
}
