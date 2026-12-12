package com.codivora.tx.service;

import com.codivora.tx.entity.InventoryItem;
import com.codivora.tx.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {
  private final InventoryRepository inventory;

  public InventoryService(InventoryRepository inventory) {
    this.inventory = inventory;
  }

  @Transactional(propagation = Propagation.REQUIRED)
  public void decrement(String sku, int quantity) {
    InventoryItem item =
        inventory.findBySku(sku).orElseThrow(() -> new IllegalStateException("unknown sku " + sku));
    item.setAvailable(item.getAvailable() - quantity);
    inventory.save(item);
  }
}
