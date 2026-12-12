package com.codivora.layers.config;

import com.codivora.layers.domain.InventoryItem;
import com.codivora.layers.repository.InventoryRepository;
import com.codivora.layers.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

  private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

  private final InventoryRepository inventoryRepository;
  private final OrderService orderService;

  public DataSeeder(InventoryRepository inventoryRepository, OrderService orderService) {
    this.inventoryRepository = inventoryRepository;
    this.orderService = orderService;
  }

  @Override
  public void run(String... args) {
    inventoryRepository.save(new InventoryItem("WIDGET", 5));
    inventoryRepository.save(new InventoryItem("GADGET", 2));
    log.info(
        "seed: inventory ready; controller injected {} (an interface, DIP)",
        orderService.getClass().getSimpleName());
  }
}
