
package com.workconnect.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import com.workconnect.model.UserPayment;

import com.workconnect.model.Payment;
import com.workconnect.util.DBConnection;

public class PaymentDAO {

    // Method 1: Retrieve payment details

    public Payment getPaymentDetails(int bookingId, int userId)
            throws SQLException {

        String sql = "SELECT b.id, w.name, w.category, b.total_amount "
                + "FROM bookings b "
                + "INNER JOIN workers w ON b.worker_id = w.id "
                + "WHERE b.id = ? "
                + "AND b.user_id = ? "
                + "AND b.status = 'COMPLETED' "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM payments p "
                + "WHERE p.booking_id = b.id)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Payment(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getBigDecimal("total_amount")
                    );
                }
            }
        }

        return null;
    }

    // Method 2: Record simulated payment

    public boolean makePayment(int bookingId,
                               int userId,
                               String method)
            throws SQLException {

        if (!"UPI".equals(method)
                && !"CARD".equals(method)
                && !"NET_BANKING".equals(method)) {

            throw new IllegalArgumentException(
                "Invalid payment method");
        }

        String transactionId =
                "WC-DEMO-" + UUID.randomUUID().toString();

        String sql = "INSERT INTO payments "
                + "(booking_id, amount, payment_method, "
                + "transaction_id, payment_status) "
                + "SELECT b.id, b.total_amount, ?, ?, 'SUCCESS' "
                + "FROM bookings b "
                + "WHERE b.id = ? "
                + "AND b.user_id = ? "
                + "AND b.status = 'COMPLETED' "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM payments p "
                + "WHERE p.booking_id = b.id)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, method);
            ps.setString(2, transactionId);
            ps.setInt(3, bookingId);
            ps.setInt(4, userId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                return false;
            }

            throw e;
        }
    }

 // Method 3: Customer payment history

 public List<UserPayment> getUserPayments(int userId)
         throws SQLException {

     List<UserPayment> payments = new ArrayList<>();

     String sql = """
         SELECT p.booking_id,
                w.name AS worker_name,
                w.category,
                p.amount,
                p.payment_method,
                p.transaction_id,
                p.paid_at
         FROM payments p
         INNER JOIN bookings b
             ON p.booking_id = b.id
         INNER JOIN workers w
             ON b.worker_id = w.id
         WHERE b.user_id = ?
         AND p.payment_status = 'SUCCESS'
         ORDER BY p.paid_at DESC
         """;

     try (
         Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)
     ) {

         ps.setInt(1, userId);

         try (ResultSet rs = ps.executeQuery()) {

             while (rs.next()) {

                 payments.add(new UserPayment(

                     rs.getInt("booking_id"),
                     rs.getString("worker_name"),
                     rs.getString("category"),
                     rs.getBigDecimal("amount"),
                     rs.getString("payment_method"),
                     rs.getString("transaction_id"),
                     rs.getTimestamp("paid_at").toLocalDateTime()

                 ));
             }
         }
     }

     return payments;
 }

}
