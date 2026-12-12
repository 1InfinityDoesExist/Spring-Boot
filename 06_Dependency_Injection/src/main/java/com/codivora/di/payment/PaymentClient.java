package com.codivora.di.payment;

public interface PaymentClient {
  PaymentMethod method();

  Receipt pay(PaymentRequest request);
}
