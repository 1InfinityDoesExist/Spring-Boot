package com.codivora.architect.web;

import com.codivora.architect.dto.ProductView;
import com.codivora.architect.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

  private final ProductService products;

  public ProductController(ProductService products) {
    this.products = products;
  }

  @GetMapping("/{id}")
  public ProductView get(@PathVariable long id) {
    return products.get(id);
  }
}
