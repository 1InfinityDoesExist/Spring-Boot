package com.codivora.lock.deadlock;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/deadlock")
public class DeadlockController {

  private final DeadlockRunner runner;

  public DeadlockController(DeadlockRunner runner) {
    this.runner = runner;
  }

  @PostMapping("/argument-order")
  public DeadlockResult argumentOrder() {
    return runner.raceArgumentOrder();
  }

  @PostMapping("/sorted-order")
  public DeadlockResult sortedOrder() {
    return runner.raceSortedOrder();
  }
}
