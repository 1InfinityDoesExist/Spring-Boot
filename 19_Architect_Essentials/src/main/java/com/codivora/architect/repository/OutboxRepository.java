package com.codivora.architect.repository;

import com.codivora.architect.domain.OutboxEvent;
import com.codivora.architect.domain.OutboxStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {
  List<OutboxEvent> findByStatusOrderByCreatedAt(OutboxStatus status);
}
