package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminPayment(

    int id,
    int bookingId,
    String customerName,
    String workerName,
    BigDecimal amount,
    String paymentMethod,
    String transactionId,
    String paymentStatus,
    LocalDateTime paidAt

) {
}