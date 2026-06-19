package com.gundam.view;

import com.gundam.util.JDBCUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentListener;
import javax.swing.event.DocumentEvent;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class OrderPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTextField txtSearch;
    private final Vector<Object[]> originalData = new Vector<>();
    private final DecimalFormat formatTien = new DecimalFormat("#,###");
    private final SimpleDateFormat formatNgay = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

    public OrderPanel(HomeFrame mainFrame) {
        setLayout(new BorderLayout());

        // Menu trái bám biên WEST
        JPanel leftMenuPanel = new JPanel(new BorderLayout());
        leftMenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        HomeFrame.GundamButton sideBtn = new HomeFrame.GundamButton("gd3.png", "QUẢN LÝ<br>ĐƠN HÀNG");
        sideBtn.setPreferredSize(new Dimension(220, 0));
        sideBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { mainFrame.showHomeDashboard(); }
        });
        leftMenuPanel.add(sideBtn, BorderLayout.CENTER);
        add(leftMenuPanel, BorderLayout.WEST);

        // Nội dung hiển thị bảng bám biên CENTER
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 20));

        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnRefresh = new JButton("Làm mới");
        txtSearch = new JTextField(15);

        toolBar.add(new JLabel("Tìm kiếm (Mã HD hoặc Tên Khách): "));
        toolBar.add(txtSearch);
        toolBar.add(btnRefresh);
        contentPanel.add(toolBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"STT", "Mã Hóa Đơn", "Khách Hàng", "Ngày Thanh Toán", "Tổng Tiền (VND)"}, 0);
        contentPanel.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        loadOrdersFromSQL();

        // Sử dụng DocumentListener tối ưu hơn CaretListener để bắt sự kiện gõ chữ
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { search(); }
            public void removeUpdate(DocumentEvent e) { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
            private void search() { refreshTable(txtSearch.getText().trim().toLowerCase()); }
        });

        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadOrdersFromSQL(); });
    }

    private void loadOrdersFromSQL() {
        originalData.clear();
        String sql = "SELECT MaHD, NgayBan, TongTien, TenKhachHang FROM HoaDon ORDER BY MaHD DESC";
        try (Connection conn = JDBCUtil.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                originalData.add(new Object[]{
                        rs.getInt("MaHD"),
                        rs.getTimestamp("NgayBan"),
                        rs.getDouble("TongTien"),
                        rs.getString("TenKhachHang")
                });
            }
            refreshTable(null);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0);
        int stt = 1;
        for (Object[] row : originalData) {
            String maHDStr = "HD" + row[0].toString();
            String tenKhach = row[3] != null ? row[3].toString() : "Khách vãng lai";

            if (keyword == null || maHDStr.toLowerCase().contains(keyword) ||
                    tenKhach.toLowerCase().contains(keyword) || row[0].toString().contains(keyword)) {

                String ngayDinhDang = formatNgay.format((Timestamp) row[1]);
                String tienDinhDang = formatTien.format(row[2]);
                tableModel.addRow(new Object[]{stt++, maHDStr, tenKhach, ngayDinhDang, tienDinhDang});
            }
        }
    }
}