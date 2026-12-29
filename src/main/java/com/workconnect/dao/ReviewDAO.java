
package com.workconnect.dao;

import java.sql.*;

import com.workconnect.util.DBConnection;

public class ReviewDAO {

    // Method 1: Check whether booking can be reviewed

    public String findReviewableWorker(
            int bookingId, int userId)
            throws SQLException {

        String sql = """
            SELECT w.name
            FROM bookings b
            INNER JOIN workers w
            ON b.worker_id = w.id
            WHERE b.id = ?
            AND b.user_id = ?
            AND b.status = 'COMPLETED'
            AND NOT EXISTS (
                SELECT 1 FROM reviews r
                WHERE r.booking_id = b.id
            )
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getString("name");
                }
            }
        }

        return null;
    }

    // Method 2: Submit review

    public boolean addReview(
            int bookingId,
            int userId,
            int rating,
            String comment) throws SQLException {

        if (rating < 1 || rating > 5 ||
            comment == null || comment.isBlank() ||
            comment.length() > 1000) {

            throw new IllegalArgumentException(
                "Invalid review");
        }

        String sql = """
            INSERT INTO reviews
            (booking_id, rating, comment)
            SELECT b.id, ?, ?
            FROM bookings b
            WHERE b.id = ?
            AND b.user_id = ?
            AND b.status = 'COMPLETED'
            AND NOT EXISTS (
                SELECT 1 FROM reviews r
                WHERE r.booking_id = b.id
            )
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, rating);
            ps.setString(2, comment);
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
}
