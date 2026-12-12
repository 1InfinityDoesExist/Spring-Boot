package com.codivora.status.dto;

import com.codivora.status.model.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReplaceOrderRequest(
    @NotBlank String customer,
    @NotBlank String product,
    @Positive int quantity,
    @NotNull OrderStatus status) {}
