package com.codivora.mvc.model.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(
    Instant timestamp, int status, String error, String stage, List<String> details) {}
