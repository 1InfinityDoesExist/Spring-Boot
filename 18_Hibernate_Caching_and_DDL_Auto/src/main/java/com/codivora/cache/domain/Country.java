package com.codivora.cache.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

@Entity
@Table(name = "countries")
@Cache(usage = CacheConcurrencyStrategy.READ_ONLY, region = "country")
public class Country {

  @Id private Long id;

  @Column(nullable = false)
  private String isoCode;

  @Column(nullable = false)
  private String name;

  protected Country() {}

  public Country(Long id, String isoCode, String name) {
    this.id = id;
    this.isoCode = isoCode;
    this.name = name;
  }

  public Long getId() {
    return id;
  }

  public String getIsoCode() {
    return isoCode;
  }

  public String getName() {
    return name;
  }
}
