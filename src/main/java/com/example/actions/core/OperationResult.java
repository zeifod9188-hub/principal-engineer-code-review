package com.example.actions.core;

public record OperationResult(
    String actionId,
    String status,
    String message
) {}
