package com.codivora.lock.inventory;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

  private static final Long PRODUCT_ID = 1L;
  private static final long RACE_WIDEN_MILLIS = 15;

  private final ProductRepository repository;
  private final JdbcTemplate jdbcTemplate;

  public InventoryService(ProductRepository repository, JdbcTemplate jdbcTemplate) {
    this.repository = repository;
    this.jdbcTemplate = jdbcTemplate;
  }

  @Transactional
  public void reset(int stock) {
    repository.deleteAll();
    repository.saveAndFlush(new Product(PRODUCT_ID, "flash-sale-item", stock));
  }

  public int currentStock() {
    return repository.findById(PRODUCT_ID).map(Product::getStock).orElse(-1);
  }

  @Transactional
  public BuyOutcome naiveBuy() {
    Integer stock =
        jdbcTemplate.queryForObject(
            "select stock from product where id = ?", Integer.class, PRODUCT_ID);
    if (stock == null || stock <= 0) {
      return BuyOutcome.rejected("out of stock (naive)");
    }
    widenRace();
    jdbcTemplate.update("update product set stock = ? where id = ?", stock - 1, PRODUCT_ID);
    return BuyOutcome.sold("bought (naive read-modify-write, absolute overwrite)");
  }

  @Transactional
  public BuyOutcome optimisticAttempt() {
    Product product = repository.findById(PRODUCT_ID).orElseThrow();
    if (product.getStock() <= 0) {
      return BuyOutcome.rejected("out of stock (optimistic)");
    }
    widenRace();
    product.decrement();
    repository.saveAndFlush(product);
    return BuyOutcome.sold("bought (optimistic @Version), stock now " + product.getStock());
  }

  @Transactional
  public BuyOutcome pessimisticBuy() {
    Product product = repository.findByIdForUpdate(PRODUCT_ID).orElseThrow();
    if (product.getStock() <= 0) {
      return BuyOutcome.rejected("out of stock (pessimistic)");
    }
    product.decrement();
    repository.saveAndFlush(product);
    return BuyOutcome.sold(
        "bought (pessimistic SELECT FOR UPDATE), stock now " + product.getStock());
  }

  @Transactional
  public BuyOutcome atomicBuy() {
    int rows = repository.decrementIfAvailable(PRODUCT_ID);
    return rows == 1
        ? BuyOutcome.sold("bought (atomic conditional UPDATE)")
        : BuyOutcome.rejected("out of stock (atomic, rows_updated=0)");
  }

  private void widenRace() {
    try {
      Thread.sleep(RACE_WIDEN_MILLIS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
