package com.codivora.beans.factory;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.stereotype.Component;

@Component("paymentClient")
public class PaymentClientFactory implements FactoryBean<PaymentClient> {

  @Override
  public PaymentClient getObject() {
    return new PaymentClient("https://pay.example.com", 3);
  }

  @Override
  public Class<?> getObjectType() {
    return PaymentClient.class;
  }

  @Override
  public boolean isSingleton() {
    return true;
  }
}
