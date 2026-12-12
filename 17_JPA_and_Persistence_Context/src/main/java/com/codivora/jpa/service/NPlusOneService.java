package com.codivora.jpa.service;

import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.dto.OrderSummary;
import com.codivora.jpa.dto.OrderView;
import com.codivora.jpa.repository.CustomerOrderRepository;
import com.codivora.jpa.support.StatementCounter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NPlusOneService {

  private final CustomerOrderRepository orders;
  private final StatementCounter counter;

  public NPlusOneService(CustomerOrderRepository orders, StatementCounter counter) {
    this.orders = orders;
    this.counter = counter;
  }

  @Transactional(readOnly = true)
  public Map<String, Object> baseline() {
    long before = counter.prepared();
    List<CustomerOrder> all = orders.findAll();
    int items = all.stream().mapToInt(o -> o.getItems().size()).sum();
    long sql = counter.prepared() - before;
    return report(
        "findAll + lazy getItems() per order",
        all.size(),
        items,
        sql,
        "1 query for orders + 1 per order to load its lazy items = the N+1 problem");
  }

  @Transactional(readOnly = true)
  public Map<String, Object> joinFetch() {
    long before = counter.prepared();
    List<OrderView> views = orders.findAllWithJoinFetch().stream().map(OrderView::from).toList();
    long sql = counter.prepared() - before;
    int items = views.stream().mapToInt(v -> v.items().size()).sum();
    return report(
        "JOIN FETCH o.customer JOIN FETCH o.items",
        views.size(),
        items,
        sql,
        "one joined query loads the whole graph up front");
  }

  @Transactional(readOnly = true)
  public Map<String, Object> entityGraph() {
    long before = counter.prepared();
    List<OrderView> views = orders.findAllWithEntityGraph().stream().map(OrderView::from).toList();
    long sql = counter.prepared() - before;
    int items = views.stream().mapToInt(v -> v.items().size()).sum();
    return report(
        "@EntityGraph(attributePaths = {customer, items})",
        views.size(),
        items,
        sql,
        "declarative fetch plan, same one-query effect as JOIN FETCH");
  }

  @Transactional(readOnly = true)
  public Map<String, Object> projection() {
    long before = counter.prepared();
    List<OrderSummary> summaries = orders.findAllSummaries();
    long sql = counter.prepared() - before;
    int items = summaries.stream().mapToInt(s -> s.itemCount().intValue()).sum();
    return report(
        "DTO projection (SELECT new OrderSummary ... COUNT(i))",
        summaries.size(),
        items,
        sql,
        "one aggregate query, no managed entities at all (read path)");
  }

  private Map<String, Object> report(
      String strategy, int orderCount, int itemCount, long sql, String note) {
    Map<String, Object> body = new LinkedHashMap<>();
    body.put("strategy", strategy);
    body.put("orders", orderCount);
    body.put("items", itemCount);
    body.put("sqlStatements", sql);
    body.put("note", note);
    return body;
  }
}
