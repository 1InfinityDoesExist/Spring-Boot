package com.codivora.jdbc.repository;

import com.codivora.jdbc.domain.Order;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;

public class OrderRowMapper implements RowMapper<Order> {
  @Override
  public Order mapRow(ResultSet rs, int rowNum) throws SQLException {
    return new Order(
        rs.getLong("id"),
        rs.getLong("customer_id"),
        rs.getString("status"),
        rs.getBigDecimal("total"));
  }
}
