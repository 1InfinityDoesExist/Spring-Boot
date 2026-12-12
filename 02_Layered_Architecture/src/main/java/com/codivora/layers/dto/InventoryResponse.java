package com.codivora.layers.dto;

import com.codivora.layers.domain.InventoryItem;

public record InventoryResponse(String sku, int available) {

  public static InventoryResponse from(InventoryItem item) {
    return new InventoryResponse(item.getSku(), item.getAvailable());
  }
}
