package com.workconnect.dao;
import com.workconnect.model.UserProfile;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.workconnect.util.DBConnection;
import com.workconnect.util.PasswordUtil;

public class UserDAO {

    // User Registration

    public void register(String name, String email,
                         String phone, String password,
                         String location)
            throws SQLException {

        String sql = "INSERT INTO users "
                + "(name,email,phone,password_hash,location) "
                + "VALUES (?,?,?,?,?)";

        String hash = PasswordUtil.hash(password);

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, hash);
            ps.setString(5, location);

            ps.executeUpdate();
        }
    }

    // User Login

    public int login(String email, String password)
            throws SQLException {

        String sql = "SELECT id,password_hash "
                   + "FROM users WHERE email=?";

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedPassword =
                        rs.getString("password_hash");

                    if (PasswordUtil.verify(
                            password, storedPassword)) {

                        return rs.getInt("id");
                    }
                }
            }
        }

        return -1;
    }
    public UserProfile getUserProfile(int userId)
            throws SQLException {

        String sql = """
            SELECT id, name, email, phone, location
            FROM users
            WHERE id = ?
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new UserProfile(

                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("location")

                    );
                }
            }
        }

        return null;
    }public boolean updateUserProfile(
            int userId,
            String name,
            String phone,
            String location) throws SQLException {

        String sql = """
            UPDATE users
            SET name = ?, phone = ?, location = ?
            WHERE id = ?
            """;

        try (
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)
        ) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, location);
            ps.setInt(4, userId);

            return ps.executeUpdate() > 0;
        }
    }
}
