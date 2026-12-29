package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record AdminBooking(

    int id,
    String customerName,
    String workerName,
    String category,
    LocalDate bookingDate,
    LocalTime bookingTime,
    int hours,
    BigDecimal totalAmount,
    String status

) {
}