package com.codivora.jdbc.repository;

import com.codivora.jdbc.domain.Order;
import com.codivora.jdbc.domain.OrderLine;
import com.codivora.jdbc.domain.OrderWithLines;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class OrderJdbcRepository {

  private final JdbcTemplate jdbc;
  private final NamedParameterJdbcTemplate named;
  private final OrderRowMapper orderRowMapper = new OrderRowMapper();

  public OrderJdbcRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
    this.jdbc = jdbc;
    this.named = named;
  }

  public List<Order> findAll() {
    return jdbc.query(
        "SELECT id, customer_id, status, total FROM orders ORDER BY id", orderRowMapper);
  }

  public Optional<Order> findById(long id) {
    try {
      Order order =
          jdbc.queryForObject(
              "SELECT id, customer_id, status, total FROM orders WHERE id = ?", orderRowMapper, id);
      return Optional.ofNullable(order);
    } catch (EmptyResultDataAccessException noRow) {
      return Optional.empty();
    }
  }

  public int countByStatus(String status) {
    Integer count =
        jdbc.queryForObject("SELECT COUNT(*) FROM orders WHERE status = ?", Integer.class, status);
    return count == null ? 0 : count;
  }

  public long insert(long customerId, String status, BigDecimal total) {
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbc.update(
        connection -> {
          PreparedStatement ps =
              connection.prepareStatement(
                  "INSERT INTO orders(customer_id, status, total) VALUES (?, ?, ?)",
                  Statement.RETURN_GENERATED_KEYS);
          ps.setLong(1, customerId);
          ps.setString(2, status);
          ps.setBigDecimal(3, total);
          return ps;
        },
        keyHolder);
    return keyHolder.getKey().longValue();
  }

  public int updateStatus(long id, String from, String to) {
    return jdbc.update("UPDATE orders SET status = ? WHERE id = ? AND status = ?", to, id, from);
  }

  public int adjustTotal(long id, BigDecimal delta) {
    return jdbc.update("UPDATE orders SET total = total + ? WHERE id = ?", delta, id);
  }

  public List<Order> search(String status, BigDecimal minTotal) {
    MapSqlParameterSource params =
        new MapSqlParameterSource().addValue("status", status).addValue("minTotal", minTotal);
    return named.query(
        "SELECT id, customer_id, status, total FROM orders"
            + " WHERE status = :status AND total >= :minTotal ORDER BY total DESC",
        params,
        orderRowMapper);
  }

  public Optional<OrderWithLines> findFullOrder(long id) {
    String sql =
        "SELECT o.id, o.customer_id, o.status, o.total,"
            + " l.id AS line_id, l.sku, l.qty, l.price"
            + " FROM orders o LEFT JOIN order_lines l ON l.order_id = o.id"
            + " WHERE o.id = ? ORDER BY l.id";
    OrderWithLines result =
        jdbc.query(
            sql,
            rs -> {
              List<OrderLine> lines = new ArrayList<>();
              long headerId = 0;
              long customerId = 0;
              String status = null;
              BigDecimal total = null;
              boolean found = false;
              while (rs.next()) {
                if (!found) {
                  headerId = rs.getLong("id");
                  customerId = rs.getLong("customer_id");
                  status = rs.getString("status");
                  total = rs.getBigDecimal("total");
                  found = true;
                }
                long lineId = rs.getLong("line_id");
                if (!rs.wasNull()) {
                  lines.add(
                      new OrderLine(
                          lineId,
                          headerId,
                          rs.getString("sku"),
                          rs.getInt("qty"),
                          rs.getBigDecimal("price")));
                }
              }
              if (!found) {
                return null;
              }
              return new OrderWithLines(headerId, customerId, status, total, List.copyOf(lines));
            },
            id);
    return Optional.ofNullable(result);
  }

  public int exportStatuses(List<String> sink) {
    AtomicInteger rows = new AtomicInteger();
    jdbc.query(
        "SELECT id, status, total FROM orders ORDER BY id",
        rs -> {
          sink.add(
              rs.getLong("id") + ":" + rs.getString("status") + ":" + rs.getBigDecimal("total"));
          rows.incrementAndGet();
        });
    return rows.get();
  }

  public void deleteBulk() {
    jdbc.update("DELETE FROM orders WHERE status = 'BULK'");
  }

  public long insertLoop(long customerId, int n) {
    long start = System.nanoTime();
    IntStream.range(0, n)
        .forEach(
            i ->
                jdbc.update(
                    "INSERT INTO orders(customer_id, status, total) VALUES (?, ?, ?)",
                    customerId,
                    "BULK",
                    BigDecimal.ONE));
    return (System.nanoTime() - start) / 1_000_000;
  }

  public long insertBatch(long customerId, int n) {
    List<Object[]> batchArgs =
        IntStream.range(0, n)
            .mapToObj(i -> new Object[] {customerId, "BULK", BigDecimal.ONE})
            .toList();
    long start = System.nanoTime();
    jdbc.batchUpdate("INSERT INTO orders(customer_id, status, total) VALUES (?, ?, ?)", batchArgs);
    return (System.nanoTime() - start) / 1_000_000;
  }
}
