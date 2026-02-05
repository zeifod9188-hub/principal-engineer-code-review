package com.example.actions.core;

import jakarta.validation.constraints.NotBlank;

public record OperationRequest(
    @NotBlank String operation, // DISMISS or CONSUME
    String consumeReason
) {}
