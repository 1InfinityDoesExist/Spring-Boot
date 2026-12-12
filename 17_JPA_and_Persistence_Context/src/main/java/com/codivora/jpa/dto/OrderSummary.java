package com.codivora.jpa.dto;

import com.codivora.jpa.domain.OrderStatus;
import java.math.BigDecimal;

public record OrderSummary(
    Long id, String customerName, OrderStatus status, BigDecimal total, Long itemCount) {}
