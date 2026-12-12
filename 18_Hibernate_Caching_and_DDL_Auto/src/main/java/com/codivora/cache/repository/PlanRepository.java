package com.codivora.cache.repository;

import com.codivora.cache.domain.Plan;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanRepository extends JpaRepository<Plan, Long> {
  Optional<Plan> findByCode(String code);
}
