package com.workconnect.model;

import java.math.BigDecimal;

public record WorkerListing(

    int id,
    String name,
    String category,
    String location,
    int experience,
    BigDecimal hourlyRate,
    double averageRating,
    int reviewCount

) {

    public WorkerListing(
            int id,
            String name,
            String category,
            String location,
            int experience,
            BigDecimal hourlyRate) {

        this(id, name, category, location,
             experience, hourlyRate, 0.0, 0);
    }
}