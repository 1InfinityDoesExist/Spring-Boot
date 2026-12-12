package com.codivora.mvc.service;

import com.codivora.mvc.model.Category;
import com.codivora.mvc.model.Product;
import com.codivora.mvc.model.dto.ProductRequest;
import java.util.List;

public interface ProductService {

  Product get(long id);

  List<Product> find(Category category);

  Product create(ProductRequest request);

  Product replace(long id, ProductRequest request);

  void delete(long id);
}
