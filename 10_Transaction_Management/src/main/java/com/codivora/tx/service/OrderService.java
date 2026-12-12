package com.codivora.tx.service;

import com.codivora.tx.entity.CustomerOrder;
import com.codivora.tx.exception.BusinessException;
import com.codivora.tx.repository.OrderRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
  private static final String SKU = "WIDGET";

  private final OrderRepository orders;
  private final InventoryService inventory;
  private final AuditService audit;
  private final ObjectProvider<OrderService> self;

  public OrderService(
      OrderRepository orders,
      InventoryService inventory,
      AuditService audit,
      ObjectProvider<OrderService> self) {
    this.orders = orders;
    this.inventory = inventory;
    this.audit = audit;
    this.self = self;
  }

  @Transactional
  public void placeOk(String item, int quantity) {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    inventory.decrement(SKU, quantity);
    audit.log("placed " + quantity + " x " + item);
  }

  @Transactional
  public void placeFailUnchecked(String item, int quantity) {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    audit.log("attempted (unchecked path) " + item);
    inventory.decrement(SKU, quantity);
    throw new IllegalStateException("payment declined");
  }

  @Transactional
  public void placeFailChecked(String item, int quantity) throws BusinessException {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    audit.log("attempted (checked path) " + item);
    throw new BusinessException("downstream reported a checked failure");
  }

  @Transactional(rollbackFor = Exception.class)
  public void placeFailCheckedFixed(String item, int quantity) throws BusinessException {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    audit.log("attempted (checked+rollbackFor path) " + item);
    throw new BusinessException("downstream reported a checked failure");
  }

  @Transactional
  public void placeSwallowed(String item, int quantity) {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    try {
      throw new IllegalStateException("inner failure that gets swallowed");
    } catch (RuntimeException ignored) {
    }
  }

  public void placeSelfInvoked(String item, int quantity) {
    this.innerSaveThenThrow(item, quantity);
  }

  public void placeSelfInvokedFixed(String item, int quantity) {
    self.getObject().innerSaveThenThrow(item, quantity);
  }

  @Transactional
  public void innerSaveThenThrow(String item, int quantity) {
    orders.save(new CustomerOrder(item, quantity, "PLACED"));
    throw new IllegalStateException("boom after the save");
  }
}
