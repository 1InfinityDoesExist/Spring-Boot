package com.codivora.jdbc.repository;

import com.codivora.jdbc.domain.Customer;
import java.sql.PreparedStatement;
import java.sql.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerJdbcRepository {

  private final JdbcTemplate jdbc;

  public CustomerJdbcRepository(JdbcTemplate jdbc) {
    this.jdbc = jdbc;
  }

  public long insert(String email, String name) {
    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbc.update(
        connection -> {
          PreparedStatement ps =
              connection.prepareStatement(
                  "INSERT INTO customers(email, name) VALUES (?, ?)",
                  Statement.RETURN_GENERATED_KEYS);
          ps.setString(1, email);
          ps.setString(2, name);
          return ps;
        },
        keyHolder);
    return keyHolder.getKey().longValue();
  }

  public Customer findById(long id) {
    return jdbc.queryForObject(
        "SELECT id, email, name FROM customers WHERE id = ?",
        (rs, rowNum) -> new Customer(rs.getLong("id"), rs.getString("email"), rs.getString("name")),
        id);
  }
}
