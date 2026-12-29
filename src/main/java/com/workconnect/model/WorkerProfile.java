package com.workconnect.model;

import java.math.BigDecimal;

public record WorkerProfile(

    String name,
    String phone,
    String category,
    String location,
    int experience,
    BigDecimal hourlyRate,
    boolean available,
    boolean approved,
    String approvalStatus

) {
}