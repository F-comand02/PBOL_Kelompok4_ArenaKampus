package com.arenakampus.dao;

import com.arenakampus.config.DatabaseConnection;
import com.arenakampus.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * DAO khusus tabel users untuk autentikasi login.
 * Tidak menampilkan JOptionPane (pemisahan lapisan DAO vs View).
 */
public class UserDao {

    public User findByUsernameAndPassword(String username, String password) throws SQLException {
        String sql = "SELECT id_user, username, password, nama_lengkap, role "
                + "FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id_user"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("nama_lengkap"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }
}
