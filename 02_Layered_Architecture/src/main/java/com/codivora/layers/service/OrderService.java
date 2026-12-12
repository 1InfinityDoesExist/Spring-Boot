package com.codivora.layers.service;

import com.codivora.layers.dto.CreateOrderRequest;
import com.codivora.layers.dto.OrderResponse;
import java.util.List;

public interface OrderService {

  OrderResponse place(CreateOrderRequest request);

  OrderResponse get(long id);

  List<OrderResponse> byCustomer(long customerId);

  List<OrderResponse> list();
}
