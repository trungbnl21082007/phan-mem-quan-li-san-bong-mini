package com.gundam.model;

public class TaiKhoan {
    private String username;
    private String hoTen;
    private String password;
    private String role;

    public TaiKhoan() {}

    public TaiKhoan(String username, String hoTen, String password, String role) {
        this.username = username;
        this.hoTen = hoTen;
        this.password = password;
        this.role = role;
    }

    // Getters and Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}