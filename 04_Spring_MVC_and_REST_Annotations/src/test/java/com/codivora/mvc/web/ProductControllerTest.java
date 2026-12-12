package com.codivora.mvc.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codivora.mvc.model.Category;
import com.codivora.mvc.model.Product;
import com.codivora.mvc.service.ProductNotFoundException;
import com.codivora.mvc.service.ProductService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockitoBean private ProductService productService;

  @Test
  void getReturnsJson() throws Exception {
    when(productService.get(1L))
        .thenReturn(new Product(1L, "SKU-A", "Widget", new BigDecimal("9.99"), Category.BOOKS));
    mockMvc
        .perform(get("/api/products/1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.sku").value("SKU-A"));
  }

  @Test
  void missingProductGives404() throws Exception {
    when(productService.get(99L)).thenThrow(new ProductNotFoundException(99L));
    mockMvc.perform(get("/api/products/99")).andExpect(status().isNotFound());
  }

  @Test
  void invalidBodyGives400() throws Exception {
    mockMvc
        .perform(
            post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"sku\":\"\",\"name\":\"\",\"price\":-1,\"category\":null}"))
        .andExpect(status().isBadRequest());
  }
}
