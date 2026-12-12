package com.codivora.di.payment;

import org.springframework.context.annotation.Primary;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service("upi")
@Primary
@Order(1)
public class UpiClient implements PaymentClient {
  @Override
  public PaymentMethod method() {
    return PaymentMethod.UPI;
  }

  @Override
  public Receipt pay(PaymentRequest request) {
    return new Receipt(
        PaymentMethod.UPI,
        request.reference(),
        request.amount(),
        "settled instantly over UPI rails");
  }
}
