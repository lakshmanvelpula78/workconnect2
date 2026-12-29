package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CustomerBooking(

    int id,
    String workerName,
    String category,
    LocalDate bookingDate,
    LocalTime bookingTime,
    int hours,
    String address,
    String description,
    BigDecimal totalAmount,
    String status,
    boolean reviewed,
    boolean paid

) {
}