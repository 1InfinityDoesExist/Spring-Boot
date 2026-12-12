package com.codivora.tx.service;

import com.codivora.tx.entity.AuditEntry;
import com.codivora.tx.entity.InventoryItem;
import com.codivora.tx.repository.AuditRepository;
import com.codivora.tx.repository.InventoryRepository;
import com.codivora.tx.repository.OrderRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StateService {
  private static final String SKU = "WIDGET";
  private static final int SEED_STOCK = 100;

  private final OrderRepository orders;
  private final InventoryRepository inventory;
  private final AuditRepository audit;

  public StateService(
      OrderRepository orders, InventoryRepository inventory, AuditRepository audit) {
    this.orders = orders;
    this.inventory = inventory;
    this.audit = audit;
  }

  @Transactional(readOnly = true)
  public StateView state() {
    List<String> orderItems =
        orders.findAll().stream()
            .map(order -> order.getItem() + " x" + order.getQuantity())
            .toList();
    int available = inventory.findBySku(SKU).map(InventoryItem::getAvailable).orElse(0);
    List<String> auditEvents = audit.findAll().stream().map(AuditEntry::getEvent).toList();
    return new StateView(orderItems, available, auditEvents);
  }

  @Transactional
  public void reset() {
    orders.deleteAll();
    audit.deleteAll();
    InventoryItem widget =
        inventory.findBySku(SKU).orElseGet(() -> new InventoryItem(SKU, SEED_STOCK));
    widget.setAvailable(SEED_STOCK);
    inventory.save(widget);
  }

  public record StateView(List<String> orders, int inventoryAvailable, List<String> audit) {}
}
