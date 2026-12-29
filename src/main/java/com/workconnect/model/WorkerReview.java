package com.workconnect.model;

import java.math.BigDecimal;

public record WorkerReview(

    int id,
    String name,
    String email,
    String phone,
    String category,
    String location,
    int experience,
    BigDecimal hourlyRate,
    boolean available,
    String approvalStatus

) {
}