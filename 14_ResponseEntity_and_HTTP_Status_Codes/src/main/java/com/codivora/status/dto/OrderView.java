package com.codivora.status.dto;

import com.codivora.status.model.Order;
import com.codivora.status.model.OrderStatus;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

@JacksonXmlRootElement(localName = "order")
public record OrderView(
    long id, String customer, String product, int quantity, OrderStatus status, long version) {

  public static OrderView of(Order order) {
    return new OrderView(
        order.getId(),
        order.getCustomer(),
        order.getProduct(),
        order.getQuantity(),
        order.getStatus(),
        order.getVersion());
  }
}
