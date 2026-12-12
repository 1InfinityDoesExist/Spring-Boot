package com.codivora.jdbc.repository;

import com.codivora.jdbc.domain.Order;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.stereotype.Repository;

@Repository
public class RawJdbcOrderRepository {

  private final DataSource dataSource;

  public RawJdbcOrderRepository(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  public List<Order> findByStatus(String status) {
    List<Order> orders = new ArrayList<>();
    Connection connection = null;
    PreparedStatement statement = null;
    ResultSet resultSet = null;
    try {
      connection = dataSource.getConnection();
      statement =
          connection.prepareStatement(
              "SELECT id, customer_id, status, total FROM orders WHERE status = ?");
      statement.setString(1, status);
      resultSet = statement.executeQuery();
      while (resultSet.next()) {
        orders.add(
            new Order(
                resultSet.getLong("id"),
                resultSet.getLong("customer_id"),
                resultSet.getString("status"),
                resultSet.getBigDecimal("total")));
      }
    } catch (SQLException e) {
      throw new IllegalStateException("raw jdbc query failed", e);
    } finally {
      if (resultSet != null) {
        try {
          resultSet.close();
        } catch (SQLException ignored) {
        }
      }
      if (statement != null) {
        try {
          statement.close();
        } catch (SQLException ignored) {
        }
      }
      if (connection != null) {
        try {
          connection.close();
        } catch (SQLException ignored) {
        }
      }
    }
    return orders;
  }
}
