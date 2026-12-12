package com.codivora.scopes.web;

import com.codivora.scopes.custom.CustomScopeProbe;
import com.codivora.scopes.prototype.FrozenConsumer;
import com.codivora.scopes.prototype.LookupConsumer;
import com.codivora.scopes.prototype.ProviderConsumer;
import com.codivora.scopes.prototype.ProxiedTaskContext;
import com.codivora.scopes.prototype.ProxyConsumer;
import com.codivora.scopes.prototype.TaskContext;
import com.codivora.scopes.request.InboundService;
import com.codivora.scopes.request.OutboundService;
import com.codivora.scopes.session.SessionCart;
import com.codivora.scopes.singleton.SingletonService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/scopes")
public class ScopesController {
  private final SingletonService singleton;
  private final FrozenConsumer frozen;
  private final ProviderConsumer provider;
  private final LookupConsumer lookup;
  private final ProxyConsumer proxy;
  private final InboundService inbound;
  private final OutboundService outbound;
  private final SessionCart sessionCart;
  private final CustomScopeProbe customScope;

  public ScopesController(
      SingletonService singleton,
      FrozenConsumer frozen,
      ProviderConsumer provider,
      LookupConsumer lookup,
      ProxyConsumer proxy,
      InboundService inbound,
      OutboundService outbound,
      SessionCart sessionCart,
      CustomScopeProbe customScope) {
    this.singleton = singleton;
    this.frozen = frozen;
    this.provider = provider;
    this.lookup = lookup;
    this.proxy = proxy;
    this.inbound = inbound;
    this.outbound = outbound;
    this.sessionCart = sessionCart;
    this.customScope = customScope;
  }

  @GetMapping("/singleton")
  public SingletonReport singleton() {
    return new SingletonReport(singleton.instanceId(), singleton.recordHit());
  }

  @GetMapping("/prototype-in-singleton")
  public PrototypeReport prototypeInSingleton() {
    return new PrototypeReport(
        List.of(frozen.currentId(), frozen.currentId()),
        List.of(provider.currentId(), provider.currentId()),
        List.of(lookup.currentId(), lookup.currentId()),
        List.of(proxy.currentId(), proxy.currentId()),
        TaskContext.totalCreated(),
        ProxiedTaskContext.totalCreated());
  }

  @GetMapping("/request")
  public RequestReport request() {
    String inboundId = inbound.seenCorrelationId();
    String outboundId = outbound.seenCorrelationId();
    return new RequestReport(
        inboundId, outboundId, inboundId.equals(outboundId), inbound.proxyClass());
  }

  @GetMapping("/session")
  public SessionReport session() {
    return new SessionReport(sessionCart.cartId(), sessionCart.items());
  }

  @PostMapping("/session/items")
  public SessionReport addToCart(@RequestParam String item) {
    sessionCart.add(item);
    return new SessionReport(sessionCart.cartId(), sessionCart.items());
  }

  @GetMapping("/proxy")
  public ProxyReport proxy() {
    return new ProxyReport(inbound.proxyClass(), proxy.proxyClass());
  }

  @GetMapping("/custom")
  public CustomScopeReport custom() {
    return new CustomScopeReport(customScope.idsOnThread(), customScope.idsOnThread());
  }

  public record SingletonReport(String instanceId, long threadSafeHits) {}

  public record PrototypeReport(
      List<String> frozenTwoCalls,
      List<String> providerTwoCalls,
      List<String> lookupTwoCalls,
      List<String> proxyTwoCalls,
      int totalTaskContextsCreated,
      int totalProxiedCreated) {}

  public record RequestReport(
      String inboundSeesId, String outboundSeesId, boolean sameWithinRequest, String proxyClass) {}

  public record SessionReport(String cartId, List<String> items) {}

  public record ProxyReport(String requestScopedProxyClass, String prototypeScopedProxyClass) {}

  public record CustomScopeReport(List<String> workerThreadA, List<String> workerThreadB) {}
}
