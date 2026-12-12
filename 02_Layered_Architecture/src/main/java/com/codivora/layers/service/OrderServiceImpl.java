package com.codivora.layers.service;

import com.codivora.layers.domain.InventoryItem;
import com.codivora.layers.domain.OrderEntity;
import com.codivora.layers.dto.CreateOrderRequest;
import com.codivora.layers.dto.OrderResponse;
import com.codivora.layers.repository.InventoryRepository;
import com.codivora.layers.repository.OrderRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl implements OrderService {

  private static final BigDecimal LIMIT = new BigDecimal("100000");

  private final OrderRepository orderRepository;
  private final InventoryRepository inventoryRepository;

  public OrderServiceImpl(
      OrderRepository orderRepository, InventoryRepository inventoryRepository) {
    this.orderRepository = orderRepository;
    this.inventoryRepository = inventoryRepository;
  }

  @Override
  @Transactional
  public OrderResponse place(CreateOrderRequest request) {
    if (request.total().compareTo(LIMIT) > 0) {
      throw new OrderLimitExceededException();
    }
    InventoryItem item =
        inventoryRepository
            .findById(request.sku())
            .orElseThrow(() -> new InsufficientStockException(request.sku()));
    try {
      item.reserve(request.quantity());
    } catch (IllegalStateException ex) {
      throw new InsufficientStockException(request.sku());
    }
    inventoryRepository.save(item);
    OrderEntity saved =
        orderRepository.save(
            new OrderEntity(
                request.orderRef(),
                request.customerId(),
                request.item(),
                request.quantity(),
                request.total(),
                request.total().multiply(new BigDecimal("0.6"))));
    return OrderResponse.from(saved);
  }

  @Override
  @Transactional(readOnly = true)
  public OrderResponse get(long id) {
    return orderRepository
        .findById(id)
        .map(OrderResponse::from)
        .orElseThrow(() -> new OrderNotFoundException(id));
  }

  @Override
  @Transactional(readOnly = true)
  public List<OrderResponse> byCustomer(long customerId) {
    return orderRepository.findByCustomerId(customerId).stream().map(OrderResponse::from).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<OrderResponse> list() {
    return orderRepository.findAll().stream().map(OrderResponse::from).toList();
  }
}
