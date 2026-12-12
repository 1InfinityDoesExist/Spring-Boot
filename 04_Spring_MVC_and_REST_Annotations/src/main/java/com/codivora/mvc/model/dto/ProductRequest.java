package com.codivora.mvc.model.dto;

import com.codivora.mvc.model.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank @Size(min = 3, max = 40) String sku,
    @NotBlank String name,
    @NotNull @Positive BigDecimal price,
    @NotNull Category category) {}
