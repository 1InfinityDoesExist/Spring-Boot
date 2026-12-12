package com.codivora.cache.repository;

import com.codivora.cache.domain.Country;
import jakarta.persistence.QueryHint;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

public interface CountryRepository extends JpaRepository<Country, Long> {

  @QueryHints(@QueryHint(name = "org.hibernate.cacheable", value = "true"))
  @Query("SELECT c FROM Country c ORDER BY c.name")
  List<Country> findAllCached();
}
