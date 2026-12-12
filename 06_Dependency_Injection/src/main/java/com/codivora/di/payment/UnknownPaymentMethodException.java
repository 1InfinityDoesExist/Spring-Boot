package com.codivora.di.payment;

import java.util.Set;

public class UnknownPaymentMethodException extends RuntimeException {
  public UnknownPaymentMethodException(String requested, Set<PaymentMethod> supported) {
    super("no PaymentClient bean for method '" + requested + "'; supported=" + supported);
  }
}
