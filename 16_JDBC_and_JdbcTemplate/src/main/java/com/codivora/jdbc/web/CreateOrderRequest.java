package com.codivora.jdbc.web;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotNull @Positive Long customerId, @NotNull @Positive BigDecimal total) {}
