package com.codivora.lock.anomaly;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/anomaly")
public class AnomalyController {

  private final AnomalyService service;

  public AnomalyController(AnomalyService service) {
    this.service = service;
  }

  @GetMapping("/dirty-read")
  public AnomalyResult dirtyRead(@RequestParam(defaultValue = "READ_UNCOMMITTED") String level) {
    return service.dirtyRead(level);
  }

  @GetMapping("/non-repeatable-read")
  public AnomalyResult nonRepeatableRead(
      @RequestParam(defaultValue = "READ_COMMITTED") String level) {
    return service.nonRepeatableRead(level);
  }

  @GetMapping("/phantom-read")
  public AnomalyResult phantomRead(@RequestParam(defaultValue = "READ_COMMITTED") String level) {
    return service.phantomRead(level);
  }

  @GetMapping("/ladder")
  public List<AnomalyResult> ladder() {
    return List.of(
        service.dirtyRead("READ_UNCOMMITTED"),
        service.dirtyRead("READ_COMMITTED"),
        service.nonRepeatableRead("READ_COMMITTED"),
        service.nonRepeatableRead("REPEATABLE_READ"),
        service.phantomRead("READ_COMMITTED"),
        service.phantomRead("SERIALIZABLE"));
  }
}
