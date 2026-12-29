package com.workconnect.model;

import java.math.BigDecimal;

public record Payment(
    int bookingId,
    String workerName,
    String category,
    BigDecimal amount
) {
}