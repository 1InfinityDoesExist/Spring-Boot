package com.codivora.status.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
    @NotBlank String customer, @NotBlank String product, @Positive int quantity) {}
