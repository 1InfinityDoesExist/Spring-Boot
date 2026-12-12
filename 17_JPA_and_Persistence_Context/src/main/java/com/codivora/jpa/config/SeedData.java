package com.codivora.jpa.config;

import com.codivora.jpa.domain.Customer;
import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.domain.OrderItem;
import com.codivora.jpa.domain.OrderStatus;
import com.codivora.jpa.repository.CustomerOrderRepository;
import com.codivora.jpa.repository.CustomerRepository;
import java.math.BigDecimal;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SeedData {

  @Bean
  public ApplicationRunner seed(SeedRunner runner) {
    return args -> runner.load();
  }

  @Configuration
  static class SeedRunner {

    private final CustomerRepository customers;
    private final CustomerOrderRepository orders;

    SeedRunner(CustomerRepository customers, CustomerOrderRepository orders) {
      this.customers = customers;
      this.orders = orders;
    }

    @Transactional
    public void load() {
      Customer ada = customers.save(new Customer("Ada Lovelace"));
      Customer alan = customers.save(new Customer("Alan Turing"));
      seedOrders(ada, 3);
      seedOrders(alan, 3);
    }

    private void seedOrders(Customer customer, int count) {
      for (int i = 1; i <= count; i++) {
        CustomerOrder order =
            new CustomerOrder(customer, i % 2 == 0 ? OrderStatus.PAID : OrderStatus.NEW);
        order.addItem(
            new OrderItem("SKU-" + customer.getId() + "-" + i + "-A", 1, new BigDecimal("19.90")));
        order.addItem(
            new OrderItem("SKU-" + customer.getId() + "-" + i + "-B", 2, new BigDecimal("5.50")));
        orders.save(order);
      }
    }
  }
}
