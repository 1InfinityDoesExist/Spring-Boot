package com.codivora.jdbc.web;

import com.codivora.jdbc.domain.Customer;
import com.codivora.jdbc.repository.CustomerJdbcRepository;
import com.codivora.jdbc.service.CustomerService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

  private final CustomerService customerService;
  private final CustomerJdbcRepository customerRepository;

  public CustomerController(
      CustomerService customerService, CustomerJdbcRepository customerRepository) {
    this.customerService = customerService;
    this.customerRepository = customerRepository;
  }

  @GetMapping("/{id}")
  public Customer byId(@PathVariable long id) {
    return customerRepository.findById(id);
  }

  @PostMapping
  public ResponseEntity<Map<String, Object>> register(
      @Valid @RequestBody CreateCustomerRequest request) {
    long id = customerService.register(request.email(), request.name());
    return ResponseEntity.created(URI.create("/api/customers/" + id)).body(Map.of("id", id));
  }
}
