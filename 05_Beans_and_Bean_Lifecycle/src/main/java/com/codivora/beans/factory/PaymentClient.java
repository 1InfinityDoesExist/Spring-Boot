package com.codivora.beans.factory;

public class PaymentClient {

  private final String endpoint;
  private final int retries;

  public PaymentClient(String endpoint, int retries) {
    this.endpoint = endpoint;
    this.retries = retries;
  }

  public String describe() {
    return "PaymentClient(endpoint=" + endpoint + ", retries=" + retries + ")";
  }
}
