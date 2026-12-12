package com.codivora.di.payment;

import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class PaymentRouter {
  private final EnumMap<PaymentMethod, PaymentClient> byMethod;
  private final List<PaymentMethod> discoveryOrder;

  public PaymentRouter(List<PaymentClient> clients) {
    this.byMethod =
        clients.stream()
            .collect(
                Collectors.toMap(
                    PaymentClient::method,
                    Function.identity(),
                    (a, b) -> a,
                    () -> new EnumMap<>(PaymentMethod.class)));
    this.discoveryOrder = clients.stream().map(PaymentClient::method).toList();
  }

  public Receipt route(String rawMethod, PaymentRequest request) {
    PaymentMethod method = parse(rawMethod);
    return byMethod.get(method).pay(request);
  }

  public List<PaymentMethod> discoveryOrder() {
    return discoveryOrder;
  }

  public Set<PaymentMethod> supported() {
    return byMethod.keySet();
  }

  private PaymentMethod parse(String rawMethod) {
    try {
      PaymentMethod method = PaymentMethod.valueOf(rawMethod.trim().toUpperCase());
      if (!byMethod.containsKey(method)) {
        throw new UnknownPaymentMethodException(rawMethod, byMethod.keySet());
      }
      return method;
    } catch (IllegalArgumentException e) {
      throw new UnknownPaymentMethodException(rawMethod, byMethod.keySet());
    }
  }
}
