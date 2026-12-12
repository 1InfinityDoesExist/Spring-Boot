package com.codivora.tx.repository;

import com.codivora.tx.entity.InventoryItem;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryRepository extends JpaRepository<InventoryItem, Long> {
  Optional<InventoryItem> findBySku(String sku);
}
