package com.workconnect.dao;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

import com.workconnect.model.AdminUser;
import com.workconnect.model.AdminPayment;
import com.workconnect.model.AdminBooking;
import com.workconnect.model.WorkerReview;

import com.workconnect.util.DBConnection;
import com.workconnect.util.PasswordUtil;

public class AdminDAO {

    // 1. Create administrator account

    public void createAdmin(String name, String email,
                            String password)
            throws SQLException {

        String sql = "INSERT INTO admins "
                   + "(name,email,password_hash) "
                   + "VALUES (?,?,?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash(password));

            ps.executeUpdate();
        }
    }

    // 2. Admin login

    public int login(String email, String password)
            throws SQLException {

        String sql = "SELECT id,password_hash "
                   + "FROM admins WHERE email=?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    if (PasswordUtil.verify(
                            password,
                            rs.getString("password_hash"))) {

                        return rs.getInt("id");
                    }
                }
            }
        }

        return -1;
    }

    // 3. Common method for dashboard statistics

    private int count(String sql) throws SQLException {

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }

    // 4. Count registered customers

    public int countUsers() throws SQLException {

        return count("SELECT COUNT(*) FROM users");
    }

    // 5. Count total worker profiles

    public int countWorkers() throws SQLException {

        return count("SELECT COUNT(*) FROM workers");
    }

    // 6. Count pending workers

    public int countPendingWorkers() throws SQLException {

        return count("SELECT COUNT(*) FROM workers "
                   + "WHERE approval_status='PENDING'");
    }

    // 7. Count approved workers

    public int countApprovedWorkers() throws SQLException {

        return count("SELECT COUNT(*) FROM workers "
                   + "WHERE approved=1 "
                   + "AND approval_status='APPROVED'");
    }

    // 8. Retrieve all workers

    public List<WorkerReview> getAllWorkers()
            throws SQLException {

        List<WorkerReview> workers = new ArrayList<>();

        String sql = """
            SELECT w.*, a.email
            FROM workers w
            INNER JOIN worker_accounts a
                ON w.account_id = a.id
            ORDER BY w.id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                WorkerReview worker = new WorkerReview(

                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("category"),
                    rs.getString("location"),
                    rs.getInt("experience"),
                    rs.getBigDecimal("hourly_rate"),
                    rs.getBoolean("available"),
                    rs.getString("approval_status")

                );

                workers.add(worker);
            }
        }

        return workers;
    }

    // 9. Approve or reject worker

    public boolean updateWorkerStatus(
            int workerId, String status)
            throws SQLException {

        if (workerId <= 0) {

            throw new IllegalArgumentException(
                    "Invalid worker ID");
        }

        if (!"APPROVED".equals(status) &&
            !"REJECTED".equals(status)) {

            throw new IllegalArgumentException(
                    "Invalid approval status");
        }

        String sql = """
            UPDATE workers
            SET approved = ?, approval_status = ?
            WHERE id = ?
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setBoolean(1, "APPROVED".equals(status));

            ps.setString(2, status);

            ps.setInt(3, workerId);

            return ps.executeUpdate() > 0;
        }
    }

    // 10. Retrieve all registered customers

    public List<AdminUser> getAllUsers()
            throws SQLException {

        List<AdminUser> users = new ArrayList<>();

        String sql = """
            SELECT id, name, email, phone, location
            FROM users
            ORDER BY id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                users.add(new AdminUser(

                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("location")

                ));
            }
        }

        return users;
    }

    // 11. Retrieve all customer bookings

    public List<AdminBooking> getAllBookings()
            throws SQLException {

        List<AdminBooking> bookings = new ArrayList<>();

        String sql = """
            SELECT b.id,
                   u.name AS customer_name,
                   w.name AS worker_name,
                   w.category,
                   b.booking_date,
                   b.booking_time,
                   b.hours,
                   b.total_amount,
                   b.status
            FROM bookings b
            INNER JOIN users u
                ON b.user_id = u.id
            INNER JOIN workers w
                ON b.worker_id = w.id
            ORDER BY b.id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                bookings.add(new AdminBooking(

                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getString("worker_name"),
                    rs.getString("category"),
                    rs.getDate("booking_date").toLocalDate(),
                    rs.getTime("booking_time").toLocalTime(),
                    rs.getInt("hours"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("status")

                ));
            }
        }

        return bookings;
    }

    // 12. Retrieve all demo payment transactions

    public List<AdminPayment> getAllPayments()
            throws SQLException {

        List<AdminPayment> payments = new ArrayList<>();

        String sql = """
            SELECT p.id,
                   p.booking_id,
                   u.name AS customer_name,
                   w.name AS worker_name,
                   p.amount,
                   p.payment_method,
                   p.transaction_id,
                   p.payment_status,
                   p.paid_at
            FROM payments p
            INNER JOIN bookings b
                ON p.booking_id = b.id
            INNER JOIN users u
                ON b.user_id = u.id
            INNER JOIN workers w
                ON b.worker_id = w.id
            ORDER BY p.id DESC
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                Timestamp paidAt = rs.getTimestamp("paid_at");

                payments.add(new AdminPayment(

                    rs.getInt("id"),
                    rs.getInt("booking_id"),
                    rs.getString("customer_name"),
                    rs.getString("worker_name"),
                    rs.getBigDecimal("amount"),
                    rs.getString("payment_method"),
                    rs.getString("transaction_id"),
                    rs.getString("payment_status"),
                    paidAt == null
                        ? null : paidAt.toLocalDateTime()

                ));
            }
        }

        return payments;
    }
}