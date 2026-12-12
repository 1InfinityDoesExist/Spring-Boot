package com.codivora.config.gateway;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class RealPaymentGateway implements PaymentGateway {
  @Override
  public String describe() {
    return "REAL gateway (live network client, active only under the prod profile)";
  }
}
