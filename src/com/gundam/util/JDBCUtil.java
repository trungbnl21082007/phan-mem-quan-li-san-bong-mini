package com.gundam.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JDBCUtil {

    // Hàm mở kết nối dùng chung cho toàn bộ dự án (LoginFrame, SalesPanel sẽ gọi hàm này)
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // 1. Nạp thư viện điều khiển SQL Server Driver
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

            // 2. Cấu hình thông tin chuẩn xác theo máy của bạn
            String serverName = "DESKTOP-74S139L";
            String instanceName = "SQLEXPRESS01";
            String databaseName = "QuanLyGundam";
            String user = "sa";
            String password = "123456";

            // 3. Chuỗi URL kết nối thông minh
            String connectionUrl = "jdbc:sqlserver://" + serverName + "\\" + instanceName + ";"
                    + "databaseName=" + databaseName + ";"
                    + "user=" + user + ";"
                    + "password=" + password + ";"
                    + "encrypt=true;trustServerCertificate=true;";

            // 4. Tiến hành bắt tay kết nối
            conn = DriverManager.getConnection(connectionUrl);

        } catch (ClassNotFoundException e) {
            System.err.println("❌ Lỗi: Thiếu file driver mssql-jdbc jar trong thư viện dự án!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("❌ Lỗi kết nối: Vui lòng kiểm tra lại trạng thái hoạt động của SQLEXPRESS01 hoặc cổng TCP/IP.");
            e.printStackTrace();
        }
        return conn;
    }

    // Hàm đóng kết nối an toàn sau khi truy vấn xong dữ liệu
    public static void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Hàm main giữ lại để bạn có thể nhấn chuột phải chọn "Run" test đường truyền độc lập bất cứ lúc nào
    public static void main(String[] args) {
        System.out.println("Đang tiến hành chạy thử nghiệm kết nối dịch vụ...");
        Connection testConn = JDBCUtil.getConnection();
        if (testConn != null) {
            System.out.println("👉 Kết nối THÀNH CÔNG đến cơ sở dữ liệu!");
            JDBCUtil.closeConnection(testConn);
        } else {
            System.err.println("❌ Kết nối THẤT BẠI! Vui lòng kiểm tra log lỗi phía trên.");
        }
    }
}