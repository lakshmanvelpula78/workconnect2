package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record WorkerPayment(

    int bookingId,
    String customerName,
    BigDecimal amount,
    String paymentMethod,
    String transactionId,
    LocalDateTime paidAt

) {
}