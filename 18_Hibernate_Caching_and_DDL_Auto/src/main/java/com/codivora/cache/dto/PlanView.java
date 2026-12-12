package com.codivora.cache.dto;

import com.codivora.cache.domain.Plan;
import java.io.Serializable;
import java.math.BigDecimal;

public record PlanView(Long id, String code, String displayName, BigDecimal monthlyPrice)
    implements Serializable {

  public static PlanView from(Plan plan) {
    return new PlanView(
        plan.getId(), plan.getCode(), plan.getDisplayName(), plan.getMonthlyPrice());
  }
}
