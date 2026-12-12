package com.codivora.lock.anomaly;

import jakarta.annotation.PostConstruct;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.springframework.stereotype.Service;

@Service
public class AnomalyService {

  private static final int TODAY = 20260101;
  private final DataSource dataSource;

  public AnomalyService(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  @PostConstruct
  void createSchema() {
    execute(
        "create table if not exists account (id int primary key, balance int)",
        "merge into account key(id) values (1, 100)",
        "create table if not exists order_row (id int primary key, order_day int)",
        "delete from order_row",
        "insert into order_row values (1, " + TODAY + ")");
  }

  public AnomalyResult dirtyRead(String levelName) {
    resetAccount();
    int level = IsolationLevels.jdbcConstant(levelName);
    try (Connection writer = dataSource.getConnection();
        Connection reader = dataSource.getConnection()) {
      writer.setAutoCommit(false);
      exec(writer, "update account set balance = 999 where id = 1");

      reader.setAutoCommit(false);
      reader.setTransactionIsolation(level);
      int observed = readBalance(reader);
      reader.rollback();
      writer.rollback();

      boolean anomaly = observed == 999;
      return new AnomalyResult(
          "DIRTY_READ",
          levelName,
          "100 (last committed value)",
          observed + (anomaly ? " (uncommitted draft)" : " (committed value)"),
          anomaly,
          anomaly
              ? "ANOMALY: reader trusted a value the writer never committed"
              : "PREVENTED: reader only sees committed data");
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }

  public AnomalyResult nonRepeatableRead(String levelName) {
    resetAccount();
    int level = IsolationLevels.jdbcConstant(levelName);
    try (Connection reader = dataSource.getConnection()) {
      reader.setAutoCommit(false);
      reader.setTransactionIsolation(level);
      int firstRead = readBalance(reader);
      commitBalance(150);
      int secondRead = readBalance(reader);
      reader.rollback();

      boolean anomaly = firstRead != secondRead;
      return new AnomalyResult(
          "NON_REPEATABLE_READ",
          levelName,
          String.valueOf(firstRead),
          String.valueOf(secondRead),
          anomaly,
          anomaly
              ? "ANOMALY: same row, same query, two answers in one transaction"
              : "PREVENTED: the row is pinned to one snapshot for the transaction");
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }

  public AnomalyResult phantomRead(String levelName) {
    resetOrders();
    int level = IsolationLevels.jdbcConstant(levelName);
    try (Connection reader = dataSource.getConnection()) {
      reader.setAutoCommit(false);
      reader.setTransactionIsolation(level);
      int firstCount = countOrders(reader);
      insertOrderCommitted();
      int secondCount = countOrders(reader);
      reader.rollback();

      boolean anomaly = firstCount != secondCount;
      return new AnomalyResult(
          "PHANTOM_READ",
          levelName,
          firstCount + " rows",
          secondCount + " rows",
          anomaly,
          anomaly
              ? "ANOMALY: a new row appeared inside the queried range"
              : "PREVENTED: the result set is pinned to one snapshot");
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }

  private int readBalance(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("select balance from account where id = 1")) {
      rs.next();
      return rs.getInt(1);
    }
  }

  private int countOrders(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement();
        ResultSet rs =
            statement.executeQuery("select count(*) from order_row where order_day = " + TODAY)) {
      rs.next();
      return rs.getInt(1);
    }
  }

  private void commitBalance(int balance) {
    execute("update account set balance = " + balance + " where id = 1");
  }

  private void insertOrderCommitted() {
    execute(
        "insert into order_row values ("
            + (int) (System.nanoTime() % 1_000_000)
            + ", "
            + TODAY
            + ")");
  }

  private void resetAccount() {
    execute("update account set balance = 100 where id = 1");
  }

  private void resetOrders() {
    execute("delete from order_row", "insert into order_row values (1, " + TODAY + ")");
  }

  private void exec(Connection connection, String sql) throws SQLException {
    try (Statement statement = connection.createStatement()) {
      statement.execute(sql);
    }
  }

  private void execute(String... statements) {
    try (Connection connection = dataSource.getConnection();
        Statement statement = connection.createStatement()) {
      for (String sql : statements) {
        statement.execute(sql);
      }
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }
}
