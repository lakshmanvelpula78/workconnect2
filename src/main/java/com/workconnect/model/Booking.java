
package com.workconnect.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record Booking(

    int id,
    int userId,
    int workerId,
    LocalDate bookingDate,
    LocalTime bookingTime,
    int hours,
    BigDecimal hourlyRate,
    BigDecimal totalAmount,
    String address,
    String description,
    String status

) {
}
