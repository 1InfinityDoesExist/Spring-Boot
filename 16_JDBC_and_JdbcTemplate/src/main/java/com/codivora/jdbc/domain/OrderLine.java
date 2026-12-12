package com.codivora.jdbc.domain;

import java.math.BigDecimal;

public record OrderLine(long id, long orderId, String sku, int qty, BigDecimal price) {}
