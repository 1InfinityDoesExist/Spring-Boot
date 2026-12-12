package com.codivora.cache.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "plans")
public class Plan {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String code;

  private String displayName;
  private BigDecimal monthlyPrice;
  private int trialDays;

  protected Plan() {}

  public Plan(String code, String displayName, BigDecimal monthlyPrice, int trialDays) {
    this.code = code;
    this.displayName = displayName;
    this.monthlyPrice = monthlyPrice;
    this.trialDays = trialDays;
  }

  public Long getId() {
    return id;
  }

  public String getCode() {
    return code;
  }

  public String getDisplayName() {
    return displayName;
  }

  public BigDecimal getMonthlyPrice() {
    return monthlyPrice;
  }

  public int getTrialDays() {
    return trialDays;
  }
}
