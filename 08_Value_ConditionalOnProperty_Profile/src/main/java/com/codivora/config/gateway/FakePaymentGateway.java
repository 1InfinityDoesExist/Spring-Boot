package com.codivora.config.gateway;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!prod")
public class FakePaymentGateway implements PaymentGateway {
  @Override
  public String describe() {
    return "FAKE gateway (in-memory, active for any non-prod profile)";
  }
}
