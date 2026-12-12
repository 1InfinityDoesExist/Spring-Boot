package com.codivora.tx.service;

import com.codivora.tx.entity.AuditEntry;
import com.codivora.tx.repository.AuditRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {
  private final AuditRepository audit;

  public AuditService(AuditRepository audit) {
    this.audit = audit;
  }

  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public void log(String event) {
    audit.save(new AuditEntry(event));
  }
}
