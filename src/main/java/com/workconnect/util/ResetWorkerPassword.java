
package com.workconnect.util;

import java.sql.*;
import java.util.Scanner;
import java.util.Locale;

public class ResetWorkerPassword {

    public static void main(String[] args) {

        try (Scanner sc = new Scanner(System.in)) {

            System.out.print("Enter worker email: ");

            String email = sc.nextLine().trim()
                             .toLowerCase(Locale.ROOT);

            System.out.print("Enter new password: ");

            String password = sc.nextLine();

            if (password.length() < 8 ||
                password.length() > 128) {

                System.out.println(
                    "Password must contain 8 to 128 characters.");

                return;
            }

            String sql = "UPDATE worker_accounts "
                       + "SET password_hash=? WHERE email=?";

            try (
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)
            ) {

                ps.setString(1, PasswordUtil.hash(password));

                ps.setString(2, email);

                int rows = ps.executeUpdate();

                if (rows > 0) {

                    System.out.println(
                        "Worker password reset successfully!");

                } else {

                    System.out.println(
                        "Worker email not found.");
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}
