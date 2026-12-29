package com.workconnect.util;


import java.sql.Connection;

public class TestConnection {

    public static void main(String[] args) {

        try (Connection con = DBConnection.getConnection()) {

            System.out.println(
                "Database Connected Successfully!");

            System.out.println(
                "Welcome to WorkConnect");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}

