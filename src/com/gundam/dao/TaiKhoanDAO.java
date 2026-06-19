package com.gundam.dao;

import com.gundam.model.TaiKhoan;
import com.gundam.util.JDBCUtil;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TaiKhoanDAO {

    // Hàm mã hóa bảo mật SHA-256 cho mật khẩu trước khi lưu hoặc so sánh
    public static String hashPassword(String base) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(base.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public TaiKhoan checkLogin(String username, String password) {
        String sql = "SELECT role, hoTen FROM TaiKhoan WHERE username=? AND password=?";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password)); // So sánh mã băm bảo mật

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TaiKhoan tk = new TaiKhoan();
                    tk.setUsername(username);
                    tk.setHoTen(rs.getString("hoTen"));
                    String role = rs.getString("role");
                    tk.setRole((role == null || role.trim().isEmpty()) ? "User" : role.trim());
                    return tk;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isUsernameExists(String username) {
        String sql = "SELECT username FROM TaiKhoan WHERE username=?";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean registerAccount(TaiKhoan tk) {
        String sql = "INSERT INTO TaiKhoan(username, hoTen, password, role) VALUES(?,?,?,'User')";
        try (Connection conn = JDBCUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tk.getUsername());
            ps.setString(2, tk.getHoTen());
            ps.setString(3, hashPassword(tk.getPassword())); // Lưu mật khẩu đã băm bảo mật

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}