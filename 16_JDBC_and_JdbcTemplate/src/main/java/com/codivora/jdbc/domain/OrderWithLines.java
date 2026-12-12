package com.codivora.jdbc.domain;

import java.math.BigDecimal;
import java.util.List;

public record OrderWithLines(
    long id, long customerId, String status, BigDecimal total, List<OrderLine> lines) {}
