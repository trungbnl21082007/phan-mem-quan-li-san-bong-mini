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
import java.util.Vector;

public class SalesPanel extends JPanel {
    private final DefaultTableModel tableModelSP, tableModelGioHang;
    private final JTable tableSP, tableGioHang;
    private final JTextField txtSearch, txtMaSP, txtSoLuong, txtTenKhach, txtVoucher;
    private final JLabel lblTongTien;
    private final Vector<Object[]> originalDataSP = new Vector<>();
    private final DecimalFormat formatTien = new DecimalFormat("#,###");
    private double tongTienHoaDon = 0;
    private final HomeFrame mainFrame;

    public SalesPanel(HomeFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(15, 0));
        setBackground(new Color(240, 240, 240));

        // 1. BANNER TRÁI ĐIỀU HƯỚNG
        JPanel leftBanner = new JPanel(new BorderLayout());
        HomeFrame.GundamButton sideBtn = new HomeFrame.GundamButton("gd2.png", "BÁN HÀNG<br>(POS)");
        sideBtn.setPreferredSize(new Dimension(180, 0));
        sideBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { mainFrame.showHomeDashboard(); }
        });
        leftBanner.add(sideBtn, BorderLayout.CENTER);
        add(leftBanner, BorderLayout.WEST);

        // NỘI DUNG CHÍNH CHIA ĐÔI
        JPanel mainContent = new JPanel(new GridLayout(1, 2, 15, 0));
        mainContent.setOpaque(false);
        add(mainContent, BorderLayout.CENTER);

        // CỘT TRÁI: SẢN PHẨM
        JPanel pnlLeftSP = new JPanel(new BorderLayout(0, 10));
        pnlLeftSP.setBorder(BorderFactory.createTitledBorder("Danh sách Sản phẩm"));

        JPanel pnlTopSearch = new JPanel(new BorderLayout(5, 5));
        txtSearch = new JTextField();
        pnlTopSearch.add(new JLabel(" Tìm kiếm: "), BorderLayout.WEST);
        pnlTopSearch.add(txtSearch, BorderLayout.CENTER);

        JPanel pnlQuickInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlQuickInput.add(new JLabel("Mã SP:")); txtMaSP = new JTextField(6); pnlQuickInput.add(txtMaSP);
        pnlQuickInput.add(new JLabel("SL:")); txtSoLuong = new JTextField("1", 3); pnlQuickInput.add(txtSoLuong);
        JButton btnAddCart = new JButton("Thêm"); pnlQuickInput.add(btnAddCart);
        pnlTopSearch.add(pnlQuickInput, BorderLayout.SOUTH);
        pnlLeftSP.add(pnlTopSearch, BorderLayout.NORTH);

        tableModelSP = new DefaultTableModel(new String[]{"Mã SP", "Tên mô hình", "Tồn kho", "Giá"}, 0);
        tableSP = new JTable(tableModelSP);
        pnlLeftSP.add(new JScrollPane(tableSP), BorderLayout.CENTER);
        mainContent.add(pnlLeftSP);

        // CỘT PHẢI: GIỎ HÀNG & FORM THANH TOÁN
        JPanel pnlRightCart = new JPanel(new BorderLayout(0, 10));
        pnlRightCart.setBorder(BorderFactory.createTitledBorder("Giỏ hàng & Thanh toán"));

        tableModelGioHang = new DefaultTableModel(new String[]{"Tên SP", "Số lượng", "Giá"}, 0);
        tableGioHang = new JTable(tableModelGioHang);
        JPanel pnlCartTableContainer = new JPanel(new BorderLayout(0, 5));
        pnlCartTableContainer.add(new JScrollPane(tableGioHang), BorderLayout.CENTER);

        JPanel pnlCartActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton btnDeleteCart = new JButton("Xóa món"), btnAdjustQty = new JButton("Sửa số lượng");
        pnlCartActions.add(btnAdjustQty); pnlCartActions.add(btnDeleteCart);
        pnlCartTableContainer.add(pnlCartActions, BorderLayout.SOUTH);
        pnlRightCart.add(pnlCartTableContainer, BorderLayout.CENTER);

        // FORM TÍNH TIỀN (CHỈ CÒN TÊN KHÁCH - VOUCHER - TỔNG TIỀN)
        JPanel pnlPayment = new JPanel(new BorderLayout(0, 10));
        JPanel pnlFields = new JPanel(new GridLayout(3, 2, 5, 10));
        pnlFields.add(new JLabel("Tên khách hàng:")); txtTenKhach = new JTextField(); pnlFields.add(txtTenKhach);
        pnlFields.add(new JLabel("Mã giảm giá (Voucher):")); txtVoucher = new JTextField(); pnlFields.add(txtVoucher);
        pnlFields.add(new JLabel("TỔNG TIỀN:")); lblTongTien = new JLabel("0 VND"); lblTongTien.setForeground(Color.RED); lblTongTien.setFont(new Font("Arial", Font.BOLD, 15)); pnlFields.add(lblTongTien);
        pnlPayment.add(pnlFields, BorderLayout.CENTER);

        JButton btnCheckout = new JButton("XÁC NHẬN THANH TOÁN");
        btnCheckout.setFont(new Font("Arial", Font.BOLD, 14));
        btnCheckout.setBackground(new Color(0, 102, 204));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setPreferredSize(new Dimension(0, 40));
        pnlPayment.add(btnCheckout, BorderLayout.SOUTH);
        pnlRightCart.add(pnlPayment, BorderLayout.SOUTH);

        mainContent.add(pnlRightCart);

        loadDataFromSQL();

        tableSP.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableSP.getSelectedRow();
                if(r != -1) txtMaSP.setText(tableModelSP.getValueAt(r, 0).toString());
            }
        });

        txtSearch.getDocument().addDocumentListener(new SimpleDocListener(e -> refreshTableSP(txtSearch.getText().trim().toLowerCase())));

        btnAddCart.addActionListener(e -> {
            String ma = txtMaSP.getText().trim().toUpperCase();
            String slStr = txtSoLuong.getText().trim();
            if(ma.isEmpty() || slStr.isEmpty()) return;
            try {
                int slMua = Integer.parseInt(slStr);
                if(slMua <= 0) return;
                Object[] spGoc = originalDataSP.stream().filter(row -> row[0].toString().equalsIgnoreCase(ma)).findFirst().orElse(null);
                if(spGoc == null || slMua > (int) spGoc[2]) {
                    JOptionPane.showMessageDialog(this, "Mã không đúng hoặc vượt quá hàng tồn kho!");
                    return;
                }
                String ten = spGoc[1].toString();
                int dongTrung = -1;
                for(int i = 0; i < tableModelGioHang.getRowCount(); i++) {
                    if(tableModelGioHang.getValueAt(i, 0).toString().equals(ten)) { dongTrung = i; break; }
                }
                if(dongTrung != -1) {
                    int slCu = Integer.parseInt(tableModelGioHang.getValueAt(dongTrung, 1).toString());
                    if(slCu + slMua > (int) spGoc[2]) return;
                    tableModelGioHang.setValueAt(slCu + slMua, dongTrung, 1);
                } else {
                    tableModelGioHang.addRow(new Object[]{ten, slMua, formatTien.format(spGoc[3])});
                }
                tinhTongTien(); txtSoLuong.setText("1");
            } catch(Exception ex) {}
        });

        btnAdjustQty.addActionListener(e -> {
            int row = tableGioHang.getSelectedRow();
            if (row == -1) return;
            String tenSP = tableModelGioHang.getValueAt(row, 0).toString();
            int tonKhoToiDa = originalDataSP.stream().filter(sp -> sp[1].toString().equals(tenSP)).map(sp -> (int) sp[2]).findFirst().orElse(0);
            String input = JOptionPane.showInputDialog(this, "Nhập số lượng mới (Tối đa " + tonKhoToiDa + "):");
            if (input == null || input.trim().isEmpty()) return;
            try {
                int slMoi = Integer.parseInt(input.trim());
                if (slMoi < 0 || slMoi > tonKhoToiDa) return;
                if (slMoi == 0) tableModelGioHang.removeRow(row);
                else tableModelGioHang.setValueAt(slMoi, row, 1);
                tinhTongTien();
            } catch (Exception ex) {}
        });

        btnDeleteCart.addActionListener(e -> { int row = tableGioHang.getSelectedRow(); if(row != -1) { tableModelGioHang.removeRow(row); tinhTongTien(); } });

        btnCheckout.addActionListener(e -> {
            if(tableModelGioHang.getRowCount() == 0) return;
            String tenKhach = txtTenKhach.getText().trim().isEmpty() ? "Khách vãng lai" : txtTenKhach.getText().trim();
            String maVoucher = txtVoucher.getText().trim();
            int giamGia = 0;

            try (Connection conn = JDBCUtil.getConnection()) {
                if (!maVoucher.isEmpty()) {
                    String sqlCheckVoucher = "SELECT GiamGia FROM Voucher WHERE MaVoucher = ?";
                    try (PreparedStatement ps = conn.prepareStatement(sqlCheckVoucher)) {
                        ps.setString(1, maVoucher);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                giamGia = rs.getInt("GiamGia");
                            } else {
                                JOptionPane.showMessageDialog(this, "Mã giảm giá không tồn tại!");
                                return;
                            }
                        }
                    }
                }

                double soTienCuoiCung = Math.max(0, tongTienHoaDon - giamGia);

                conn.setAutoCommit(false);
                int maHD = 1000 + (int)(Math.random() * 8999); // Tạo ngẫu nhiên mã hóa đơn ngắn gọn, đơn giản dễ học
                String sqlHD = "INSERT INTO HoaDon (TongTien, TenKhachHang) VALUES (?, ?)";
                try (PreparedStatement psHD = conn.prepareStatement(sqlHD, Statement.RETURN_GENERATED_KEYS)) {
                    psHD.setDouble(1, soTienCuoiCung); psHD.setString(2, tenKhach); psHD.executeUpdate();
                    try (ResultSet rs = psHD.getGeneratedKeys()) { if (rs.next()) maHD = rs.getInt(1); }
                }
                try (PreparedStatement psSP = conn.prepareStatement("UPDATE SanPham SET SoLuong = SoLuong - ? WHERE TenSP = ?")) {
                    for(int i = 0; i < tableModelGioHang.getRowCount(); i++) {
                        psSP.setInt(1, Integer.parseInt(tableModelGioHang.getValueAt(i, 1).toString()));
                        psSP.setString(2, tableModelGioHang.getValueAt(i, 0).toString());
                        psSP.addBatch();
                    }
                    psSP.executeBatch();
                }
                conn.commit();

                tableModelGioHang.setRowCount(0); txtVoucher.setText(""); txtTenKhach.setText(""); tinhTongTien(); loadDataFromSQL();

                // ĐÃ SỬA LỖI: Gọi hàm chuẩn điều hướng của ứng dụng để đổi màn hình
                mainFrame.switchToPanel(new ThanhToanPanel(mainFrame, maHD, soTienCuoiCung, tenKhach));

            } catch(Exception ex) { ex.printStackTrace(); }
        });
    }

    private void loadDataFromSQL() {
        originalDataSP.clear();
        try (Connection conn = JDBCUtil.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM SanPham")) {
            while (rs.next()) originalDataSP.add(new Object[]{rs.getString("MaSP"), rs.getString("TenSP"), rs.getInt("SoLuong"), rs.getDouble("Gia")});
            refreshTableSP(null);
        } catch (Exception e) {}
    }

    private void refreshTableSP(String kw) {
        tableModelSP.setRowCount(0);
        originalDataSP.stream()
                .filter(r -> kw == null || r[1].toString().toLowerCase().contains(kw) || r[0].toString().toLowerCase().contains(kw))
                .forEach(r -> tableModelSP.addRow(new Object[]{r[0], r[1], r[2], formatTien.format(r[3])}));
    }

    private void tinhTongTien() {
        tongTienHoaDon = 0;
        for(int i = 0; i < tableModelGioHang.getRowCount(); i++) {
            int sl = Integer.parseInt(tableModelGioHang.getValueAt(i, 1).toString());
            try { tongTienHoaDon += (sl * formatTien.parse(tableModelGioHang.getValueAt(i, 2).toString()).doubleValue()); } catch(Exception e){}
        }
        lblTongTien.setText(formatTien.format(tongTienHoaDon) + " VND");
    }

    @FunctionalInterface interface SimpleRunnable { void run(DocumentEvent e); }
    private record SimpleDocListener(SimpleRunnable action) implements DocumentListener {
        public void insertUpdate(DocumentEvent e) { action.run(e); }
        public void removeUpdate(DocumentEvent e) { action.run(e); }
        public void changedUpdate(DocumentEvent e) { action.run(e); }
    }
}