package com.codivora.layers.web;

import com.codivora.layers.dto.InventoryResponse;
import com.codivora.layers.repository.InventoryRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

  private final InventoryRepository inventoryRepository;

  public InventoryController(InventoryRepository inventoryRepository) {
    this.inventoryRepository = inventoryRepository;
  }

  @GetMapping
  public List<InventoryResponse> all() {
    return inventoryRepository.findAll().stream().map(InventoryResponse::from).toList();
  }
}
