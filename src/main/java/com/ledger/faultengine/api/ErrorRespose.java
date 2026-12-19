package com.ledger.faultengine.api;

import java.time.Instant;

public record ErrorRespose(
    String correlationId,
    String code,
    int status,
    String message,
    Instant timestamp
){}
