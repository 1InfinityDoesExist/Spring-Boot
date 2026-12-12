package com.codivora.jdbc.domain;

import java.math.BigDecimal;

public record Order(long id, long customerId, String status, BigDecimal total) {}
