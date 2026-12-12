package com.codivora.jdbc.service;

import com.codivora.jdbc.exception.EmailTakenException;
import com.codivora.jdbc.repository.CustomerJdbcRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

  private final CustomerJdbcRepository customers;

  public CustomerService(CustomerJdbcRepository customers) {
    this.customers = customers;
  }

  public long register(String email, String name) {
    try {
      return customers.insert(email, name);
    } catch (DuplicateKeyException duplicate) {
      throw new EmailTakenException(email);
    }
  }
}
