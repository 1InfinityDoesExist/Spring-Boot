package com.codivora.mvc.service;

public class ProductNotFoundException extends RuntimeException {

  public ProductNotFoundException(long id) {
    super("No product with id " + id);
  }
}
