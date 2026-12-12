package com.codivora.lock.inventory;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

  private final ConcurrencyRunner runner;
  private final InventoryService inventory;

  public InventoryController(ConcurrencyRunner runner, InventoryService inventory) {
    this.runner = runner;
    this.inventory = inventory;
  }

  @GetMapping("/stock")
  public Map<String, Object> stock() {
    return Map.of("stock", inventory.currentStock());
  }

  @PostMapping("/reset")
  public Map<String, Object> reset(@RequestParam(defaultValue = "5") int stock) {
    inventory.reset(stock);
    return Map.of("stock", inventory.currentStock());
  }

  @PostMapping("/race/{strategy}")
  public RaceResult race(
      @PathVariable String strategy,
      @RequestParam(defaultValue = "20") int buyers,
      @RequestParam(defaultValue = "5") int stock) {
    return runner.run(strategy, buyers, stock);
  }
}
