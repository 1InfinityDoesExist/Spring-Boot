package com.codivora.errors.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
    @NotBlank String customer, @NotBlank String item, @Min(1) int quantity) {}
