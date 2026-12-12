package com.codivora.jpa.service;

import com.codivora.jpa.domain.Customer;
import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.domain.OrderStatus;
import com.codivora.jpa.support.StatementCounter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EntityStateService {

  @PersistenceContext private EntityManager em;

  private final StatementCounter counter;

  public EntityStateService(StatementCounter counter) {
    this.counter = counter;
  }

  @Transactional
  public List<Map<String, Object>> traceStates() {
    List<Map<String, Object>> trace = new ArrayList<>();

    Customer customer = new Customer("Grace Hopper");
    trace.add(observe("new Customer()", "TRANSIENT", customer, customer.getId()));

    em.persist(customer);
    trace.add(observe("em.persist(customer)", "MANAGED", customer, customer.getId()));

    em.flush();
    em.detach(customer);
    trace.add(observe("em.detach(customer)", "DETACHED", customer, customer.getId()));

    Customer merged = em.merge(customer);
    trace.add(observe("em.merge(customer)", "MANAGED (new copy)", merged, merged.getId()));

    em.remove(merged);
    trace.add(observe("em.remove(merged)", "REMOVED", merged, merged.getId()));

    em.flush();
    return trace;
  }

  @Transactional
  public Map<String, Object> mergeTrap() {
    Customer customer = new Customer("Katherine Johnson");
    em.persist(customer);
    em.flush();
    em.detach(customer);
    customer.setName("Katherine G. Johnson");

    Customer merged = em.merge(customer);
    boolean sameReference = merged == customer;
    boolean mergedManaged = em.contains(merged);
    boolean originalManaged = em.contains(customer);

    em.remove(merged);
    em.flush();

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("mergeReturnedSameReference", sameReference);
    body.put("returnedInstanceIsManaged", mergedManaged);
    body.put("originalInstanceStillDetached", !originalManaged);
    body.put(
        "note",
        "merge() copies detached state onto a MANAGED copy and returns it; the original stays"
            + " detached — always keep the return value");
    return body;
  }

  @Transactional(readOnly = true)
  public Map<String, Object> getReferenceVsFind(long id) {
    long beforeRef = counter.prepared();
    CustomerOrder reference = em.getReference(CustomerOrder.class, id);
    long refSql = counter.prepared() - beforeRef;
    Long referenceId = reference.getId();

    long beforeTouch = counter.prepared();
    OrderStatus status = reference.getStatus();
    long touchSql = counter.prepared() - beforeTouch;

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("getReferenceSqlStatements", refSql);
    body.put("id", referenceId);
    body.put("touchNonIdFieldSqlStatements", touchSql);
    body.put("status", status.name());
    body.put(
        "note",
        "getReference returns a lazy proxy with ZERO SQL (id known); touching a non-id field runs"
            + " the SELECT — ideal for setting FKs without loading");
    return body;
  }

  private Map<String, Object> observe(String step, String expectedState, Object entity, Long id) {
    Map<String, Object> row = new LinkedHashMap<>();
    row.put("step", step);
    row.put("expectedState", expectedState);
    row.put("managedNow", em.contains(entity));
    row.put("id", id);
    return row;
  }
}
