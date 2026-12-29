
package com.workconnect.dao;

import java.sql.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.workconnect.model.WorkerListing;
import com.workconnect.util.DBConnection;

public class WorkerDAO {

    // Method 1: Display approved workers

    public List<WorkerListing> getApprovedWorkers()
            throws SQLException {

        return searchWorkers("", "", null);
    }

    // Method 2: Search workers with ratings

    public List<WorkerListing> searchWorkers(
            String category,
            String location,
            BigDecimal maxRate) throws SQLException {

        List<WorkerListing> workers = new ArrayList<>();

        String sql = """
            SELECT w.id, w.name, w.category,
                   w.location, w.experience,
                   w.hourly_rate,
                   COALESCE(rv.avg_rating, 0) AS avg_rating,
                   COALESCE(rv.review_count, 0) AS review_count
            FROM workers w
            LEFT JOIN (
                SELECT b.worker_id,
                       AVG(r.rating) AS avg_rating,
                       COUNT(r.id) AS review_count
                FROM reviews r
                INNER JOIN bookings b
                ON r.booking_id = b.id
                GROUP BY b.worker_id
            ) rv ON rv.worker_id = w.id
            WHERE w.approved = 1
            AND w.approval_status = 'APPROVED'
            AND w.available = 1
            """;

        List<Object> params = new ArrayList<>();

        if (category != null && !category.isBlank()) {

            sql += " AND w.category = ?";
            params.add(category);
        }

        if (location != null && !location.isBlank()) {

            sql += " AND LOCATE(LOWER(?), LOWER(w.location)) > 0";
            params.add(location);
        }

        if (maxRate != null) {

            sql += " AND w.hourly_rate <= ?";
            params.add(maxRate);
        }

        sql += " ORDER BY w.hourly_rate ASC";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            for (int i = 0; i < params.size(); i++) {

                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    workers.add(new WorkerListing(

                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getInt("experience"),
                        rs.getBigDecimal("hourly_rate"),
                        rs.getDouble("avg_rating"),
                        rs.getInt("review_count")

                    ));
                }
            }
        }

        return workers;
    }
}
