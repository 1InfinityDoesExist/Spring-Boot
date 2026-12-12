package com.codivora.architect.service;

import com.codivora.architect.config.ShopProperties;
import com.codivora.architect.domain.CustomerOrder;
import com.codivora.architect.domain.OrderStatus;
import com.codivora.architect.domain.OutboxEvent;
import com.codivora.architect.domain.Product;
import com.codivora.architect.dto.OrderView;
import com.codivora.architect.exception.InsufficientStockException;
import com.codivora.architect.exception.OrderNotFoundException;
import com.codivora.architect.exception.ProductNotFoundException;
import com.codivora.architect.exception.QuantityLimitException;
import com.codivora.architect.repository.OrderRepository;
import com.codivora.architect.repository.OutboxRepository;
import com.codivora.architect.repository.ProductRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final ProductRepository products;
  private final OrderRepository orders;
  private final OutboxRepository outbox;
  private final ShopProperties config;
  private final Counter ordersPlaced;

  public OrderService(
      ProductRepository products,
      OrderRepository orders,
      OutboxRepository outbox,
      ShopProperties config,
      MeterRegistry meterRegistry) {
    this.products = products;
    this.orders = orders;
    this.outbox = outbox;
    this.config = config;
    this.ordersPlaced =
        Counter.builder("shop.orders.placed")
            .description("orders successfully committed")
            .register(meterRegistry);
  }

  @Transactional
  public OrderView place(long productId, int quantity, boolean fail) {
    if (quantity > config.getMaxQuantityPerOrder()) {
      throw new QuantityLimitException(quantity, config.getMaxQuantityPerOrder());
    }
    Product product =
        products.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
    if (product.getStock() < quantity) {
      throw new InsufficientStockException(productId, quantity, product.getStock());
    }

    product.decreaseStock(quantity);
    BigDecimal total = product.getPrice().multiply(BigDecimal.valueOf(quantity));
    CustomerOrder order =
        orders.save(new CustomerOrder(productId, quantity, total, OrderStatus.CONFIRMED));
    outbox.save(
        new OutboxEvent(
            "OrderCreated", order.getId(), "productId=" + productId + ";qty=" + quantity));

    if (fail) {
      throw new IllegalStateException(
          "simulated failure after writes — order, stock decrement AND outbox event roll back"
              + " together");
    }

    ordersPlaced.increment();
    return OrderView.from(order);
  }

  @Transactional(readOnly = true)
  public OrderView find(long id) {
    return orders
        .findById(id)
        .map(OrderView::from)
        .orElseThrow(() -> new OrderNotFoundException(id));
  }
}
