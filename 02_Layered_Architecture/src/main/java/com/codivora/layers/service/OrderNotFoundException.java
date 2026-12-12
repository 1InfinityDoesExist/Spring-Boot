package com.codivora.layers.service;

public class OrderNotFoundException extends RuntimeException {

  public OrderNotFoundException(long id) {
    super("No order with id " + id);
  }
}
