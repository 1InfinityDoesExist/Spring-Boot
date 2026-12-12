package com.codivora.tx.config;

import com.codivora.tx.service.StateService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {

  @Bean
  public ApplicationRunner seedInventory(StateService state) {
    return args -> state.reset();
  }
}
