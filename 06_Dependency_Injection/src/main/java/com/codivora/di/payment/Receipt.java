package com.codivora.di.payment;

public record Receipt(PaymentMethod method, String reference, long amount, String narration) {}
