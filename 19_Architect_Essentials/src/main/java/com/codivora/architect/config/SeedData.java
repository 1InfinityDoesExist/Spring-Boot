package com.codivora.architect.config;

import com.codivora.architect.domain.Product;
import com.codivora.architect.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {

  @Bean
  public ApplicationRunner seed(ProductRepository products) {
    return args ->
        products.saveAll(
            List.of(
                new Product("Mechanical Keyboard", new BigDecimal("129.00"), 50),
                new Product("Wireless Mouse", new BigDecimal("49.00"), 5),
                new Product("4K Monitor", new BigDecimal("399.00"), 20)));
  }
}
