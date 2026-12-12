package com.codivora.jpa.service;

import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.domain.OrderStatus;
import com.codivora.jpa.support.StatementCounter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import jakarta.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PersistenceContextService {

  @PersistenceContext private EntityManager em;

  private final StatementCounter counter;

  public PersistenceContextService(StatementCounter counter) {
    this.counter = counter;
  }

  @Transactional(readOnly = true)
  public Map<String, Object> firstLevelCache(long id) {
    long before = counter.prepared();
    CustomerOrder first = em.find(CustomerOrder.class, id);
    CustomerOrder second = em.find(CustomerOrder.class, id);
    long sql = counter.prepared() - before;
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("sqlStatements", sql);
    body.put("sameInstance", first == second);
    body.put(
        "note",
        "two em.find(id) calls returned the SAME instance with ONE SELECT — the identity map (L1)");
    return body;
  }

  @Transactional
  public Map<String, Object> dirtyChecking(long id) {
    CustomerOrder order = em.find(CustomerOrder.class, id);
    OrderStatus original = order.getStatus();
    long updatesBefore = counter.entityUpdates();
    order.setStatus(OrderStatus.SHIPPED);
    em.flush();
    long updates = counter.entityUpdates() - updatesBefore;
    order.setStatus(original);
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("calledSave", false);
    body.put("updateStatementsAtFlush", updates);
    body.put(
        "note",
        "mutated a MANAGED entity with no save() call; dirty checking generated the UPDATE at flush");
    return body;
  }

  @Transactional
  public Map<String, Object> flushModes(long id) {
    CustomerOrder order = em.find(CustomerOrder.class, id);
    OrderStatus original = order.getStatus();
    order.setStatus(OrderStatus.SHIPPED);
    Long commitModeSees =
        em.createQuery("SELECT COUNT(o) FROM CustomerOrder o WHERE o.status = :status", Long.class)
            .setParameter("status", OrderStatus.SHIPPED)
            .setFlushMode(FlushModeType.COMMIT)
            .getSingleResult();
    Long autoModeSees =
        em.createQuery("SELECT COUNT(o) FROM CustomerOrder o WHERE o.status = :status", Long.class)
            .setParameter("status", OrderStatus.SHIPPED)
            .setFlushMode(FlushModeType.AUTO)
            .getSingleResult();
    order.setStatus(original);
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("pendingChange", "order " + id + " status -> SHIPPED (not committed)");
    body.put("commitModeSeesShipped", commitModeSees);
    body.put("autoModeSeesShipped", autoModeSees);
    body.put(
        "note",
        "COMMIT mode did NOT flush before the query (stale read); AUTO flushed the pending UPDATE"
            + " first so the query saw the change");
    return body;
  }
}
