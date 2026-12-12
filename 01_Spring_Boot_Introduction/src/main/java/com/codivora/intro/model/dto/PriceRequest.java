package com.codivora.intro.model.dto;

import com.codivora.intro.model.Currency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record PriceRequest(
    @NotBlank String sku, @NotNull @Positive BigDecimal amount, @NotNull Currency currency) {}
