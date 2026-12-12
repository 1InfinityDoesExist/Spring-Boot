package com.codivora.jpa.repository;

import com.codivora.jpa.domain.CustomerOrder;
import com.codivora.jpa.dto.OrderSummary;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

  @Query("SELECT DISTINCT o FROM CustomerOrder o JOIN FETCH o.customer JOIN FETCH o.items")
  List<CustomerOrder> findAllWithJoinFetch();

  @EntityGraph(attributePaths = {"customer", "items"})
  @Query("SELECT o FROM CustomerOrder o")
  List<CustomerOrder> findAllWithEntityGraph();

  @Query(
      "SELECT new com.codivora.jpa.dto.OrderSummary("
          + "o.id, o.customer.name, o.status, o.total, COUNT(i))"
          + " FROM CustomerOrder o LEFT JOIN o.items i"
          + " GROUP BY o.id, o.customer.name, o.status, o.total ORDER BY o.id")
  List<OrderSummary> findAllSummaries();
}
