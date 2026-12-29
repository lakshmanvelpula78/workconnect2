
package com.workconnect.dao;

import java.sql.*;
import com.workconnect.model.CustomerBooking;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import com.workconnect.model.BookingRequest;
import java.math.BigDecimal;
import com.workconnect.model.WorkerListing;
import com.workconnect.util.DBConnection;
import com.workconnect.model.WorkerPayment;
public class BookingDAO {

    // Method 1: Find selected worker

    public WorkerListing findWorker(int workerId)
            throws SQLException {

        String sql = """
            SELECT id, name, category, location,
                   experience, hourly_rate
            FROM workers
            WHERE id = ?
            AND approved = 1
            AND approval_status = 'APPROVED'
            AND available = 1
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, workerId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new WorkerListing(

                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getInt("experience"),
                        rs.getBigDecimal("hourly_rate")

                    );
                }
            }
        }

        return null;
    }

    // Method 2: Create booking

    public int createBooking(
            int userId,
            int workerId,
            LocalDate date,
            LocalTime time,
            int hours,
            String address,
            String description)
            throws SQLException {

        String sql = """
            INSERT INTO bookings
            (user_id, worker_id, booking_date,
             booking_time, hours, hourly_rate,
             total_amount, address, description, status)

            SELECT ?, id, ?, ?, ?, hourly_rate,
                   hourly_rate * ?, ?, ?, 'PENDING'

            FROM workers

            WHERE id = ?
            AND approved = 1
            AND approval_status = 'APPROVED'
            AND available = 1
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)
        ) {

            ps.setInt(1, userId);
            ps.setDate(2, Date.valueOf(date));
            ps.setTime(3, Time.valueOf(time));
            ps.setInt(4, hours);
            ps.setInt(5, hours);
            ps.setString(6, address);
            ps.setString(7, description);
            ps.setInt(8, workerId);

            int rows = ps.executeUpdate();

            if (rows == 0) {

                return -1;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {

                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Booking ID not returned.");
    }

public List<BookingRequest> getWorkerBookings(int accountId)
        throws SQLException {

    List<BookingRequest> bookings = new ArrayList<>();

    String sql = """
        SELECT b.*, u.name AS customer_name
        FROM bookings b
        INNER JOIN users u ON b.user_id = u.id
        INNER JOIN workers w ON b.worker_id = w.id
        WHERE w.account_id = ?
        ORDER BY b.id DESC
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                BookingRequest booking = new BookingRequest(

                    rs.getInt("id"),
                    rs.getString("customer_name"),
                    rs.getDate("booking_date").toLocalDate(),
                    rs.getTime("booking_time").toLocalTime(),
                    rs.getInt("hours"),
                    rs.getString("address"),
                    rs.getString("description"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("status")

                );

                bookings.add(booking);
            }
        }
    }

    return bookings;
}


public boolean updateBookingStatus(
        int bookingId,
        int accountId,
        String status) throws SQLException {

    String previousStatus;

    switch (status) {

        case "ACCEPTED":
        case "REJECTED":

            previousStatus = "PENDING";
            break;

        case "IN_PROGRESS":

            previousStatus = "ACCEPTED";
            break;

        case "COMPLETED":

            previousStatus = "IN_PROGRESS";
            break;

        default:

            throw new IllegalArgumentException(
                "Invalid booking status");
    }

    String sql = """
        UPDATE bookings b
        INNER JOIN workers w
        ON b.worker_id = w.id
        SET b.status = ?
        WHERE b.id = ?
        AND w.account_id = ?
        AND b.status = ?
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setString(1, status);
        ps.setInt(2, bookingId);
        ps.setInt(3, accountId);
        ps.setString(4, previousStatus);

        return ps.executeUpdate() > 0;
    }
}




public List<CustomerBooking> getUserBookings(int userId)
        throws SQLException {

    List<CustomerBooking> bookings = new ArrayList<>();

    String sql = """
        SELECT b.*, w.name AS worker_name,
               w.category,

               EXISTS (
                   SELECT 1 FROM reviews r
                   WHERE r.booking_id = b.id
               ) AS reviewed,

               EXISTS (
                   SELECT 1 FROM payments p
                   WHERE p.booking_id = b.id
                   AND p.payment_status = 'SUCCESS'
               ) AS paid

        FROM bookings b
        INNER JOIN workers w
        ON b.worker_id = w.id
        WHERE b.user_id = ?
        ORDER BY b.id DESC
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, userId);

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                bookings.add(new CustomerBooking(

                    rs.getInt("id"),
                    rs.getString("worker_name"),
                    rs.getString("category"),
                    rs.getDate("booking_date").toLocalDate(),
                    rs.getTime("booking_time").toLocalTime(),
                    rs.getInt("hours"),
                    rs.getString("address"),
                    rs.getString("description"),
                    rs.getBigDecimal("total_amount"),
                    rs.getString("status"),
                    rs.getBoolean("reviewed"),
                    rs.getBoolean("paid")

                ));
            }
        }
    }

    return bookings;
}


public boolean cancelBooking(int bookingId, int userId)
        throws SQLException {

    String sql = """
        UPDATE bookings
        SET status = 'CANCELLED'
        WHERE id = ?
        AND user_id = ?
        AND status = 'PENDING'
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, bookingId);

        ps.setInt(2, userId);

        return ps.executeUpdate() > 0;
    }
}

public int countPendingBookings(int accountId)
        throws SQLException {

    String sql = """
        SELECT COUNT(*)
        FROM bookings b
        INNER JOIN workers w
        ON b.worker_id = w.id
        WHERE w.account_id = ?
        AND b.status = 'PENDING'
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
    }

    return 0;
}

public int countCompletedJobs(int accountId)
        throws SQLException {

    String sql = """
        SELECT COUNT(*)
        FROM bookings b
        INNER JOIN workers w
        ON b.worker_id = w.id
        WHERE w.account_id = ?
        AND b.status = 'COMPLETED'
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }
    }

    return 0;
}

public BigDecimal getTotalEarnings(int accountId)
        throws SQLException {

    String sql = """
        SELECT COALESCE(SUM(b.total_amount), 0)
        FROM bookings b
        INNER JOIN workers w
        ON b.worker_id = w.id
        WHERE w.account_id = ?
        AND b.status = 'COMPLETED'
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
    }

    return BigDecimal.ZERO;
}

public BigDecimal getPaidEarnings(int accountId)
        throws SQLException {

    String sql = """
        SELECT COALESCE(SUM(p.amount), 0)
        FROM payments p
        INNER JOIN bookings b
        ON p.booking_id = b.id
        INNER JOIN workers w
        ON b.worker_id = w.id
        WHERE w.account_id = ?
        AND p.payment_status = 'SUCCESS'
        """;

    try (
        Connection con = DBConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql)
    ) {

        ps.setInt(1, accountId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return rs.getBigDecimal(1);
            }
        }
    }

    return BigDecimal.ZERO;
}
//Method 11: Get completed jobs

public List<BookingRequest> getCompletedJobs(int accountId)
     throws SQLException {

 List<BookingRequest> jobs = new ArrayList<>();

 for (BookingRequest booking : getWorkerBookings(accountId)) {

     if ("COMPLETED".equals(booking.status())) {

         jobs.add(booking);
     }
 }

 return jobs;
}

//Method 12: Get worker payment history

public List<WorkerPayment> getWorkerPayments(int accountId)
     throws SQLException {

 List<WorkerPayment> payments = new ArrayList<>();

 String sql = """
     SELECT p.booking_id,
            u.name AS customer_name,
            p.amount,
            p.payment_method,
            p.transaction_id,
            p.paid_at
     FROM payments p
     INNER JOIN bookings b
         ON p.booking_id = b.id
     INNER JOIN workers w
         ON b.worker_id = w.id
     INNER JOIN users u
         ON b.user_id = u.id
     WHERE w.account_id = ?
     AND p.payment_status = 'SUCCESS'
     ORDER BY p.paid_at DESC
     """;

 try (
     Connection con = DBConnection.getConnection();
     PreparedStatement ps = con.prepareStatement(sql)
 ) {

     ps.setInt(1, accountId);

     try (ResultSet rs = ps.executeQuery()) {

         while (rs.next()) {

             payments.add(new WorkerPayment(

                 rs.getInt("booking_id"),
                 rs.getString("customer_name"),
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
