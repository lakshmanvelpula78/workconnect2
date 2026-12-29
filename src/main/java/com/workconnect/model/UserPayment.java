package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserPayment(

    int bookingId,
    String workerName,
    String category,
    BigDecimal amount,
    String paymentMethod,
    String transactionId,
    LocalDateTime paidAt

) {
}