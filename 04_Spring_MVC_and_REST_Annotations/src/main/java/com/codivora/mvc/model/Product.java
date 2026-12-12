package com.codivora.mvc.model;

import java.math.BigDecimal;

public record Product(long id, String sku, String name, BigDecimal price, Category category) {}
