package com.codivora.di.payment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record PaymentRequest(@NotBlank String reference, @Positive long amount) {}
