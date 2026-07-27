package fitapp;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

import fitapp.DBUtil;


public class UserDAO {

    public boolean registerUser(String name, String gender, int age, String username, String password, double heightCm, double weightKg) throws SQLException {
        String sql = "INSERT INTO users (name, gender, age, username, password, height_cm, weight_kg) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, gender);
            ps.setInt(3, age);
            ps.setString(4, username);
            ps.setString(5, password); // ⚠️ hash passwords in production!
            ps.setDouble(6, heightCm);
            ps.setDouble(7, weightKg);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false; // username exists
        }
    }

    public Integer login(String username, String password) throws SQLException {
        String sql = "SELECT user_id FROM users WHERE username = ? AND password = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("user_id");
            else return null;
        }
    }

    public void updateHeight(int userId, double newHeightCm) throws SQLException {
        String sql = "UPDATE users SET height_cm = ? WHERE user_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, newHeightCm);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public double getHeight(int userId) throws SQLException {
        String sql = "SELECT height_cm FROM users WHERE user_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("height_cm");
            else return 0.0;
        }
    }
}



