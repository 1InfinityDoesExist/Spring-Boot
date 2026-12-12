package com.codivora.di.web;

import com.codivora.di.cycle.CircularDependencyProbe;
import com.codivora.di.graph.BuildOrderLog;
import com.codivora.di.payment.NetBanking;
import com.codivora.di.payment.PaymentClient;
import com.codivora.di.payment.PaymentRequest;
import com.codivora.di.payment.PaymentRouter;
import com.codivora.di.payment.Receipt;
import com.codivora.di.scope.PricingTask;
import com.codivora.di.scope.PricingWorker;
import com.codivora.di.styles.InjectionStylesDemo;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/di")
public class DiController {
  private final PaymentClient primaryClient;
  private final PaymentClient cardClient;
  private final PaymentClient netBankingClient;
  private final PaymentRouter router;
  private final InjectionStylesDemo styles;
  private final PricingWorker pricingWorker;
  private final CircularDependencyProbe cycleProbe;
  private final BuildOrderLog buildOrderLog;

  public DiController(
      PaymentClient primaryClient,
      @Qualifier("card") PaymentClient cardClient,
      @NetBanking PaymentClient netBankingClient,
      PaymentRouter router,
      InjectionStylesDemo styles,
      PricingWorker pricingWorker,
      CircularDependencyProbe cycleProbe,
      BuildOrderLog buildOrderLog) {
    this.primaryClient = primaryClient;
    this.cardClient = cardClient;
    this.netBankingClient = netBankingClient;
    this.router = router;
    this.styles = styles;
    this.pricingWorker = pricingWorker;
    this.cycleProbe = cycleProbe;
    this.buildOrderLog = buildOrderLog;
  }

  @GetMapping("/resolve")
  public ResolutionReport resolve() {
    return new ResolutionReport(
        primaryClient.method().name() + " via @Primary",
        cardClient.method().name() + " via @Qualifier(\"card\") beats @Primary",
        netBankingClient.method().name() + " via custom @NetBanking qualifier",
        primaryClient.getClass().getSimpleName());
  }

  @GetMapping("/registry")
  public RegistryReport registry() {
    return new RegistryReport(
        router.supported().stream().map(Enum::name).toList(),
        router.discoveryOrder().stream().map(Enum::name).toList());
  }

  @PostMapping("/pay/{method}")
  public Receipt pay(@PathVariable String method, @Valid @RequestBody PaymentRequest request) {
    return router.route(method, request);
  }

  @GetMapping("/styles")
  public StyleReport styles() {
    return new StyleReport(
        styles.constructorInjected(),
        styles.fieldInjected(),
        styles.optionalPresent(),
        styles.demonstrate());
  }

  @GetMapping("/scope/prototype")
  public ScopeReport prototype() {
    return new ScopeReport(
        pricingWorker.frozenId(),
        pricingWorker.freshId(),
        pricingWorker.freshId(),
        PricingTask.totalCreated());
  }

  @GetMapping("/cycle")
  public CycleReport cycle() {
    return new CycleReport(
        cycleProbe.constructorCycleOutcome(),
        cycleProbe.fieldCycleOutcome(),
        cycleProbe.lazyCycleOutcome());
  }

  @GetMapping("/graph")
  public GraphReport graph() {
    return new GraphReport(buildOrderLog.order());
  }

  public record ResolutionReport(
      String primary, String qualified, String customQualified, String primaryClass) {}

  public record RegistryReport(List<String> supported, List<String> discoveryOrder) {}

  public record StyleReport(
      boolean constructorInjected,
      boolean fieldInjected,
      boolean optionalDependencyPresent,
      String output) {}

  public record ScopeReport(
      String frozenId, String freshIdCall1, String freshIdCall2, int totalPrototypesCreated) {}

  public record CycleReport(String constructorCycle, String fieldCycle, String lazyCycle) {}

  public record GraphReport(List<String> leafFirstBuildOrder) {}
}
