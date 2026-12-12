package com.codivora.lock.isolation;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/isolation")
public class IsolationController {

  private final IsolationProofService service;

  public IsolationController(IsolationProofService service) {
    this.service = service;
  }

  @GetMapping("/proof")
  public Map<String, String> proof() {
    return Map.of(
        "annotated_READ_COMMITTED", service.readCommitted(),
        "annotated_REPEATABLE_READ", service.repeatableRead(),
        "annotated_SERIALIZABLE", service.serializable(),
        "mechanism",
            "@Transactional(isolation=...) calls Connection.setTransactionIsolation before the SQL");
  }
}
