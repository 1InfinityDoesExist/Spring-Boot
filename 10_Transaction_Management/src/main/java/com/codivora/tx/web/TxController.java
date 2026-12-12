package com.codivora.tx.web;

import com.codivora.tx.exception.BusinessException;
import com.codivora.tx.service.OrderService;
import com.codivora.tx.service.StateService;
import com.codivora.tx.service.StateService.StateView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tx")
public class TxController {
  private final OrderService orders;
  private final StateService state;

  public TxController(OrderService orders, StateService state) {
    this.orders = orders;
    this.state = state;
  }

  @GetMapping("/state")
  public StateView state() {
    return state.state();
  }

  @PostMapping("/ok")
  public ScenarioReport ok() {
    state.reset();
    orders.placeOk("keyboard", 5);
    return new ScenarioReport(
        "commit: order saved, inventory decremented, audit written", "none", state.state());
  }

  @PostMapping("/fail-unchecked")
  public ScenarioReport failUnchecked() {
    state.reset();
    String caught = run(() -> orders.placeFailUnchecked("keyboard", 5));
    return new ScenarioReport(
        "RuntimeException rolls back order + inventory; audit (REQUIRES_NEW) survives",
        caught,
        state.state());
  }

  @PostMapping("/fail-checked")
  public ScenarioReport failChecked() {
    state.reset();
    String caught = run(() -> orders.placeFailChecked("keyboard", 5));
    return new ScenarioReport(
        "checked exception COMMITS by default (the trap): order persists", caught, state.state());
  }

  @PostMapping("/fail-checked-fixed")
  public ScenarioReport failCheckedFixed() {
    state.reset();
    String caught = run(() -> orders.placeFailCheckedFixed("keyboard", 5));
    return new ScenarioReport(
        "rollbackFor=Exception.class makes the checked exception roll back", caught, state.state());
  }

  @PostMapping("/swallowed")
  public ScenarioReport swallowed() {
    state.reset();
    orders.placeSwallowed("keyboard", 5);
    return new ScenarioReport(
        "exception caught inside the method -> proxy sees success -> COMMIT of half-done work",
        "none",
        state.state());
  }

  @PostMapping("/self")
  public ScenarioReport self() {
    state.reset();
    String caught = run(() -> orders.placeSelfInvoked("keyboard", 5));
    return new ScenarioReport(
        "self-invocation bypasses the proxy -> no method tx -> the saved order is NOT rolled back",
        caught,
        state.state());
  }

  @PostMapping("/self-fixed")
  public ScenarioReport selfFixed() {
    state.reset();
    String caught = run(() -> orders.placeSelfInvokedFixed("keyboard", 5));
    return new ScenarioReport(
        "self-injected proxy re-enters the boundary -> the save rolls back correctly",
        caught,
        state.state());
  }

  @PostMapping("/reset")
  public StateView reset() {
    state.reset();
    return state.state();
  }

  private String run(ThrowingRunnable action) {
    try {
      action.run();
      return "none";
    } catch (Exception e) {
      return e.getClass().getSimpleName() + ": " + e.getMessage();
    }
  }

  @FunctionalInterface
  private interface ThrowingRunnable {
    void run() throws BusinessException;
  }

  public record ScenarioReport(String expected, String caught, StateView state) {}
}
