package com.codivora.config.web;

import com.codivora.config.audit.AuditLogger;
import com.codivora.config.audit.DefaultAuditLogger;
import com.codivora.config.banner.EnvironmentBanner;
import com.codivora.config.gateway.PaymentGateway;
import com.codivora.config.pricing.PricingEngine;
import com.codivora.config.properties.PayProperties;
import com.codivora.config.value.RuntimeValues;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/config")
public class ConfigController {
  private static final String PRECEDENCE_KEY = "demo.precedence.value";

  private final RuntimeValues values;
  private final PayProperties pay;
  private final PricingEngine pricing;
  private final PaymentGateway gateway;
  private final EnvironmentBanner banner;
  private final AuditLogger auditLogger;
  private final ObjectProvider<DefaultAuditLogger> defaultAuditProvider;
  private final ConfigurableEnvironment environment;

  public ConfigController(
      RuntimeValues values,
      PayProperties pay,
      PricingEngine pricing,
      PaymentGateway gateway,
      EnvironmentBanner banner,
      AuditLogger auditLogger,
      ObjectProvider<DefaultAuditLogger> defaultAuditProvider,
      ConfigurableEnvironment environment) {
    this.values = values;
    this.pay = pay;
    this.pricing = pricing;
    this.gateway = gateway;
    this.banner = banner;
    this.auditLogger = auditLogger;
    this.defaultAuditProvider = defaultAuditProvider;
    this.environment = environment;
  }

  @GetMapping("/value")
  public ValueReport value() {
    return new ValueReport(values.motd(), values.computedMaxRetries());
  }

  @GetMapping("/properties")
  public PropertiesReport properties() {
    return new PropertiesReport(
        pay.url(),
        pay.timeout().toString(),
        pay.timeout().toMillis(),
        pay.maxPayload().toBytes(),
        pay.regions(),
        pay.retry().attempts(),
        pay.retry().backoff().toMillis());
  }

  @GetMapping("/pricing")
  public FeatureReport pricing() {
    return new FeatureReport(
        environment.getProperty("features.new-pricing", "false"),
        pricing.getClass().getSimpleName(),
        pricing.version());
  }

  @GetMapping("/gateway")
  public ProfileBeanReport gateway() {
    return new ProfileBeanReport(
        List.of(environment.getActiveProfiles()),
        gateway.getClass().getSimpleName(),
        gateway.describe());
  }

  @GetMapping("/audit")
  public AuditReport audit() {
    return new AuditReport(auditLogger.name(), defaultAuditProvider.getIfAvailable() == null);
  }

  @GetMapping("/profiles")
  public ProfilesReport profiles() {
    return new ProfilesReport(List.of(environment.getActiveProfiles()), banner.text());
  }

  @GetMapping("/precedence")
  public PrecedenceReport precedence() {
    String winner =
        environment.getPropertySources().stream()
            .filter(
                source ->
                    !"configurationProperties".equals(source.getName())
                        && source.containsProperty(PRECEDENCE_KEY))
            .map(PropertySource::getName)
            .findFirst()
            .orElse("none");
    List<String> order =
        environment.getPropertySources().stream()
            .map(PropertySource::getName)
            .filter(name -> !"configurationProperties".equals(name))
            .toList();
    return new PrecedenceReport(
        PRECEDENCE_KEY, environment.getProperty(PRECEDENCE_KEY), winner, order);
  }

  public record ValueReport(String motd, int computedMaxRetries) {}

  public record PropertiesReport(
      String url,
      String timeout,
      long timeoutMillis,
      long maxPayloadBytes,
      List<String> regions,
      int retryAttempts,
      long retryBackoffMillis) {}

  public record FeatureReport(String flag, String activeEngine, String version) {}

  public record ProfileBeanReport(
      List<String> activeProfiles, String activeGateway, String description) {}

  public record AuditReport(String activeAuditLogger, boolean defaultBackedOff) {}

  public record ProfilesReport(List<String> activeProfiles, String banner) {}

  public record PrecedenceReport(
      String key, String value, String winningSource, List<String> sourceOrderHighestFirst) {}
}
