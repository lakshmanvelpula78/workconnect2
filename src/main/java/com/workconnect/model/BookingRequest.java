package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record BookingRequest(

    int id,
    String customerName,
    LocalDate bookingDate,
    LocalTime bookingTime,
    int hours,
    String address,
    String description,
    BigDecimal totalAmount,
    String status

) {
}