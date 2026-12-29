
package com.workconnect.dao;

import java.sql.*;
import java.math.BigDecimal;

import com.workconnect.util.DBConnection;
import com.workconnect.util.PasswordUtil;
import com.workconnect.model.WorkerProfile;

public class WorkerAccountDAO {

    // 1. Worker Registration

    public void register(String email, String password)
            throws SQLException {

        String sql = "INSERT INTO worker_accounts "
                   + "(email, password_hash) VALUES (?, ?)";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);
            ps.setString(2, PasswordUtil.hash(password));

            ps.executeUpdate();
        }
    }

    // 2. Worker Login

    public int login(String email, String password)
            throws SQLException {

        String sql = "SELECT id, password_hash "
                   + "FROM worker_accounts WHERE email = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    if (PasswordUtil.verify(password,
                            rs.getString("password_hash"))) {

                        return rs.getInt("id");
                    }
                }
            }
        }

        return -1;
    }

    // 3. Retrieve Worker Profile

    public WorkerProfile findProfessionalProfile(int accountId)
            throws SQLException {

        String sql = "SELECT * FROM workers WHERE account_id = ?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, accountId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                	return new WorkerProfile(
                		    rs.getString("name"),
                		    rs.getString("phone"),
                		    rs.getString("category"),
                		    rs.getString("location"),
                		    rs.getInt("experience"),
                		    rs.getBigDecimal("hourly_rate"),
                		    rs.getBoolean("available"),
                		    rs.getBoolean("approved"),
                		    rs.getString("approval_status")
                		);        }
            }
        }

        return null;
    }

    // 4. Save or Update Worker Profile

    public void saveProfessionalProfile(
            int accountId, WorkerProfile profile)
            throws SQLException {

    	String sql = """
    		    INSERT INTO workers
    		    (account_id, name, phone, category, location,
    		     experience, hourly_rate, available, approved,
    		     approval_status)
    		    VALUES (?, ?, ?, ?, ?, ?, ?, ?, FALSE, 'PENDING')

    		    ON DUPLICATE KEY UPDATE
    		    name = ?,
    		    phone = ?,
    		    category = ?,
    		    location = ?,
    		    experience = ?,
    		    hourly_rate = ?,
    		    available = ?,
    		    approved = FALSE,
    		    approval_status = 'PENDING'
    		    """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, accountId);

            ps.setString(2, profile.name());
            ps.setString(3, profile.phone());
            ps.setString(4, profile.category());
            ps.setString(5, profile.location());
            ps.setInt(6, profile.experience());
            ps.setBigDecimal(7, profile.hourlyRate());
            ps.setBoolean(8, profile.available());

            ps.setString(9, profile.name());
            ps.setString(10, profile.phone());
            ps.setString(11, profile.category());
            ps.setString(12, profile.location());
            ps.setInt(13, profile.experience());
            ps.setBigDecimal(14, profile.hourlyRate());
            ps.setBoolean(15, profile.available());

            ps.executeUpdate();
        }
    }
}
