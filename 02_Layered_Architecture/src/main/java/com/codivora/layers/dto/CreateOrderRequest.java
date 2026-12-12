package com.codivora.layers.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CreateOrderRequest(
    @NotBlank String orderRef,
    @NotNull @Positive Long customerId,
    @NotBlank String sku,
    @NotBlank String item,
    @Positive int quantity,
    @NotNull @Positive BigDecimal total) {}
