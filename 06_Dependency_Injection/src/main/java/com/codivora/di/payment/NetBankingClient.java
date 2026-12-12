package com.codivora.di.payment;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

@Service("netbanking")
@NetBanking
@Order(3)
public class NetBankingClient implements PaymentClient {
  @Override
  public PaymentMethod method() {
    return PaymentMethod.NETBANKING;
  }

  @Override
  public Receipt pay(PaymentRequest request) {
    return new Receipt(
        PaymentMethod.NETBANKING,
        request.reference(),
        request.amount(),
        "redirected to the bank portal and confirmed");
  }
}
