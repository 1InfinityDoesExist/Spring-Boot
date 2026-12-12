package com.codivora.mvc.service;

import com.codivora.mvc.model.Category;
import com.codivora.mvc.model.Product;
import com.codivora.mvc.model.dto.ProductRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class ProductServiceImpl implements ProductService {

  private final Map<Long, Product> store = new ConcurrentHashMap<>();
  private final AtomicLong sequence = new AtomicLong();

  public ProductServiceImpl() {
    seed("SKU-PHONE", "Smartphone", new BigDecimal("699.00"), Category.ELECTRONICS);
    seed("SKU-NOVEL", "Paperback Novel", new BigDecimal("12.50"), Category.BOOKS);
    seed("SKU-RICE", "Basmati Rice 5kg", new BigDecimal("18.75"), Category.GROCERY);
  }

  private void seed(String sku, String name, BigDecimal price, Category category) {
    long id = sequence.incrementAndGet();
    store.put(id, new Product(id, sku, name, price, category));
  }

  @Override
  public Product get(long id) {
    Product product = store.get(id);
    if (product == null) {
      throw new ProductNotFoundException(id);
    }
    return product;
  }

  @Override
  public List<Product> find(Category category) {
    return store.values().stream()
        .filter(product -> category == null || product.category() == category)
        .sorted((a, b) -> Long.compare(a.id(), b.id()))
        .toList();
  }

  @Override
  public Product create(ProductRequest request) {
    long id = sequence.incrementAndGet();
    Product product =
        new Product(id, request.sku(), request.name(), request.price(), request.category());
    store.put(id, product);
    return product;
  }

  @Override
  public Product replace(long id, ProductRequest request) {
    get(id);
    Product product =
        new Product(id, request.sku(), request.name(), request.price(), request.category());
    store.put(id, product);
    return product;
  }

  @Override
  public void delete(long id) {
    if (store.remove(id) == null) {
      throw new ProductNotFoundException(id);
    }
  }
}
