package com.codivora.jpa.web;

import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.service.EntityStateService;
import com.codivora.jpa.service.LazyInitService;
import com.codivora.jpa.service.NPlusOneService;
import com.codivora.jpa.service.PersistenceContextService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.LazyInitializationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jpa")
public class JpaDemoController {

  private final EntityStateService stateService;
  private final PersistenceContextService contextService;
  private final NPlusOneService nPlusOneService;
  private final LazyInitService lazyInitService;

  public JpaDemoController(
      EntityStateService stateService,
      PersistenceContextService contextService,
      NPlusOneService nPlusOneService,
      LazyInitService lazyInitService) {
    this.stateService = stateService;
    this.contextService = contextService;
    this.nPlusOneService = nPlusOneService;
    this.lazyInitService = lazyInitService;
  }

  @GetMapping("/states")
  public List<Map<String, Object>> states() {
    return stateService.traceStates();
  }

  @GetMapping("/merge-trap")
  public Map<String, Object> mergeTrap() {
    return stateService.mergeTrap();
  }

  @GetMapping("/get-reference/{id}")
  public Map<String, Object> getReference(@PathVariable long id) {
    return stateService.getReferenceVsFind(id);
  }

  @GetMapping("/l1-cache/{id}")
  public Map<String, Object> l1Cache(@PathVariable long id) {
    return contextService.firstLevelCache(id);
  }

  @GetMapping("/dirty-checking/{id}")
  public Map<String, Object> dirtyChecking(@PathVariable long id) {
    return contextService.dirtyChecking(id);
  }

  @GetMapping("/flush-modes/{id}")
  public Map<String, Object> flushModes(@PathVariable long id) {
    return contextService.flushModes(id);
  }

  @GetMapping("/n-plus-1")
  public Map<String, Object> nPlusOne() {
    return nPlusOneService.baseline();
  }

  @GetMapping("/n-plus-1/join-fetch")
  public Map<String, Object> joinFetch() {
    return nPlusOneService.joinFetch();
  }

  @GetMapping("/n-plus-1/entity-graph")
  public Map<String, Object> entityGraph() {
    return nPlusOneService.entityGraph();
  }

  @GetMapping("/n-plus-1/projection")
  public Map<String, Object> projection() {
    return nPlusOneService.projection();
  }

  @GetMapping("/lazy-init/{id}")
  public Map<String, Object> lazyInit(@PathVariable long id) {
    Map<String, Object> body = new LinkedHashMap<>();
    CustomerOrder detached = lazyInitService.loadDetached(id);
    try {
      int size = detached.getItems().size();
      body.put("brokenPath", "unexpected: no exception, items=" + size);
    } catch (LazyInitializationException e) {
      body.put(
          "brokenPath", "LazyInitializationException on detached.getItems(): " + e.getMessage());
    }
    body.put("fixedPath", lazyInitService.loadAsView(id));
    body.put(
        "note",
        "an entity returned from a closed transaction is DETACHED; touching a lazy field throws."
            + " Fix: fetch + map to a DTO inside the transaction.");
    return body;
  }
}
