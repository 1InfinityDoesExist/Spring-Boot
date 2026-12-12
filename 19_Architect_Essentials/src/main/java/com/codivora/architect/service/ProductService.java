package com.codivora.architect.service;

import com.codivora.architect.dto.ProductView;
import com.codivora.architect.exception.ProductNotFoundException;
import com.codivora.architect.repository.ProductRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

  private final ProductRepository products;

  public ProductService(ProductRepository products) {
    this.products = products;
  }

  @Cacheable(cacheNames = "products", key = "#id")
  public ProductView get(long id) {
    return products
        .findById(id)
        .map(ProductView::from)
        .orElseThrow(() -> new ProductNotFoundException(id));
  }
}
