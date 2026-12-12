package com.codivora.config.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "pay")
@Validated
public record PayProperties(
    @NotBlank String url,
    Duration timeout,
    DataSize maxPayload,
    List<String> regions,
    @Valid Retry retry) {

  public record Retry(@Min(1) int attempts, Duration backoff) {}
}
