package com.codivora.di.payment;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service("card")
@Order(2)
public class CardClient implements PaymentClient {
  @Override
  public PaymentMethod method() {
    return PaymentMethod.CARD;
  }

  @Override
  public Receipt pay(PaymentRequest request) {
    return new Receipt(
        PaymentMethod.CARD,
        request.reference(),
        request.amount(),
        "authorized then captured on the card network");
  }
}
