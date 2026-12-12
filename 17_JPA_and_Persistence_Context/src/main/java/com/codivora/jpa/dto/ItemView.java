package com.codivora.jpa.dto;

import java.math.BigDecimal;

public record ItemView(Long id, String sku, int qty, BigDecimal price) {}
