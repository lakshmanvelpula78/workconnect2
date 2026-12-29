
package com.workconnect.util;

import java.util.Scanner;
import java.util.Locale;

import com.workconnect.dao.AdminDAO;

public class CreateAdmin {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter admin name: ");
            String name = sc.nextLine().trim();

            System.out.print("Enter admin email: ");
            String email = sc.nextLine().trim()
                             .toLowerCase(Locale.ROOT);

            System.out.print("Enter admin password: ");
            String password = sc.nextLine();

            if (name.isBlank() || name.length() > 100 ||
                email.length() > 150 ||
                !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ||
                password.length() < 15 ||
                password.length() > 128) {

                System.out.println("Invalid admin details.");
                return;
            }

            AdminDAO dao = new AdminDAO();

            dao.createAdmin(name, email, password);

            System.out.println(
                "Admin account created successfully!");

        } catch (Exception e) {

            System.out.println("Unable to create admin.");
            e.printStackTrace();
        }
    }
}
