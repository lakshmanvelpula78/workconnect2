package com.workconnect.model;

public record AdminUser(

    int id,
    String name,
    String email,
    String phone,
    String location

) {
}