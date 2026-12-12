package com.codivora.tx.repository;

import com.codivora.tx.entity.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {}
