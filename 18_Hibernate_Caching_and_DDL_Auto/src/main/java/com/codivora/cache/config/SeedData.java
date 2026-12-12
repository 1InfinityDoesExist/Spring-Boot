package com.codivora.cache.config;

import com.codivora.cache.domain.Country;
import com.codivora.cache.domain.Plan;
import com.codivora.cache.repository.CountryRepository;
import com.codivora.cache.repository.PlanRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SeedData {

  @Bean
  public ApplicationRunner seed(SeedRunner runner) {
    return args -> runner.load();
  }

  @Configuration
  static class SeedRunner {

    private final CountryRepository countries;
    private final PlanRepository plans;

    SeedRunner(CountryRepository countries, PlanRepository plans) {
      this.countries = countries;
      this.plans = plans;
    }

    @Transactional
    public void load() {
      countries.saveAll(
          List.of(
              new Country(1L, "US", "United States"),
              new Country(2L, "IN", "India"),
              new Country(3L, "GB", "United Kingdom"),
              new Country(4L, "DE", "Germany")));
      plans.saveAll(
          List.of(
              new Plan("gold", "Gold", new BigDecimal("49.00"), 14),
              new Plan("silver", "Silver", new BigDecimal("19.00"), 7),
              new Plan("bronze", "Bronze", new BigDecimal("9.00"), 0)));
    }
  }
}
