package com.workconnect.model;

public record UserProfile(

    int id,
    String name,
    String email,
    String phone,
    String location

) {
}