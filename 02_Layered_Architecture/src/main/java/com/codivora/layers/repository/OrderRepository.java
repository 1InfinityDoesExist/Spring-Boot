package com.codivora.layers.repository;

import com.codivora.layers.domain.OrderEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

  List<OrderEntity> findByCustomerId(Long customerId);

  Optional<OrderEntity> findByOrderRef(String orderRef);
}
