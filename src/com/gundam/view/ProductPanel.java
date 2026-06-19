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

public class ProductPanel extends JPanel {
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch;
    private final Vector<Object[]> originalData = new Vector<>();
    private final DecimalFormat formatTien = new DecimalFormat("#,###");

    public ProductPanel(HomeFrame mainFrame) {
        setLayout(new BorderLayout());

        // 1. MENU TRÁI GUNDAM
        JPanel leftMenuPanel = new JPanel(new BorderLayout());
        leftMenuPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        HomeFrame.GundamButton sideBtn = new HomeFrame.GundamButton("gd1.png", "QUẢN LÝ<br>SẢN PHẨM");
        sideBtn.setPreferredSize(new Dimension(220, 0));
        sideBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { mainFrame.showHomeDashboard(); }
        });
        leftMenuPanel.add(sideBtn, BorderLayout.CENTER);
        add(leftMenuPanel, BorderLayout.WEST);

        // 2. KHU VỰC HIỂN THỊ NỘI DUNG
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 20));

        JPanel toolBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JButton btnAdd = new JButton("Thêm sản phẩm"), btnDelete = new JButton("Xóa sản phẩm"), btnEdit = new JButton("Chỉnh sửa sản phẩm"), btnRefresh = new JButton("Làm mới");
        txtSearch = new JTextField(15);

        toolBar.add(btnAdd); toolBar.add(btnDelete); toolBar.add(btnEdit);
        toolBar.add(new JLabel("  |  Tìm kiếm: ")); toolBar.add(txtSearch); toolBar.add(btnRefresh);
        contentPanel.add(toolBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"STT", "Hãng", "Mã SP", "Tên sản phẩm", "Số lượng", "Giá (VND)"}, 0);
        table = new JTable(tableModel);
        contentPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(contentPanel, BorderLayout.CENTER);

        // PHÂN QUYỀN GIAO DIỆN: Ẩn tính năng chỉnh sửa nếu quyền là "User"
        if ("User".equalsIgnoreCase(mainFrame.getUserRole())) {
            btnAdd.setVisible(false); btnEdit.setVisible(false); btnDelete.setVisible(false);
        }

        loadDataFromSQL();

        // XỬ LÝ SỰ KIỆN TÌM KIẾM VÀ LÀM MỚI
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { search(); }
            public void removeUpdate(DocumentEvent e) { search(); }
            public void changedUpdate(DocumentEvent e) { search(); }
            private void search() { refreshTable(txtSearch.getText().trim().toLowerCase()); }
        });

        btnRefresh.addActionListener(e -> { txtSearch.setText(""); loadDataFromSQL(); });

        // SỰ KIỆN THÊM VÀ SỬA
        btnAdd.addActionListener(e -> showProductDialog(mainFrame, null));

        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng để sửa!"); return; }
            // Lấy trực tiếp vector hàng thô từ TableModel nhằm đảm bảo đúng dữ liệu hiện tại
            Vector<?> rowData = (Vector<?>) tableModel.getDataVector().get(row);
            showProductDialog(mainFrame, rowData);
        });

        // SỰ KIỆN XÓA
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Vui lòng chọn dòng để xóa!"); return; }
            String maSp = table.getValueAt(row, 2).toString();
            if (JOptionPane.showConfirmDialog(this, "Bạn có chắc chắn muốn xóa sản phẩm " + maSp + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;

            try (Connection conn = JDBCUtil.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM SanPham WHERE MaSP = ?")) {
                ps.setString(1, maSp);
                ps.executeUpdate();
                loadDataFromSQL();
                JOptionPane.showMessageDialog(this, "Xóa sản phẩm thành công!");
            } catch (Exception ex) { ex.printStackTrace(); }
        });
    }

    private void loadDataFromSQL() {
        originalData.clear();
        try (Connection conn = JDBCUtil.getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM SanPham")) {
            while (rs.next()) {
                originalData.add(new Object[]{rs.getString("Hang"), rs.getString("MaSP"), rs.getString("TenSP"), rs.getInt("SoLuong"), rs.getDouble("Gia")});
            }
            refreshTable(null);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showProductDialog(JFrame parent, Vector<?> rowData) {
        boolean isEdit = (rowData != null);
        JDialog dialog = new JDialog(parent, isEdit ? "Sửa Sản Phẩm" : "Thêm Sản Phẩm", true);
        dialog.setSize(380, 360); dialog.setLocationRelativeTo(parent);
        dialog.setLayout(new GridLayout(6, 2, 10, 15));
        dialog.getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JComboBox<String> cbHang = new JComboBox<>(new String[]{"SD", "HG", "RG", "MG", "PG"});
        JTextField txtId = new JTextField(), txtName = new JTextField(), txtQty = new JTextField(), txtPrice = new JTextField();

        if (isEdit) {
            cbHang.setSelectedItem(rowData.get(1).toString());
            txtId.setText(rowData.get(2).toString()); txtId.setEditable(false);
            txtName.setText(rowData.get(3).toString());
            txtQty.setText(rowData.get(4).toString());
            // Loại bỏ dấu phân tách hàng nghìn để đưa về chuỗi số thực Double chuẩn
            txtPrice.setText(rowData.get(5).toString().replace(",", ""));
        }

        // Tự động add nhanh các thành phần vào Layout lưới
        Component[] components = {
                new JLabel("Hãng:"), cbHang, new JLabel("Mã sản phẩm:"), txtId,
                new JLabel("Tên sản phẩm:"), txtName, new JLabel("Số lượng:"), txtQty,
                new JLabel("Giá tiền:"), txtPrice
        };
        for (Component c : components) dialog.add(c);

        JButton btnConfirm = new JButton("Xác Nhận"); dialog.add(btnConfirm);

        btnConfirm.addActionListener(e -> {
            try (Connection conn = JDBCUtil.getConnection()) {
                String sql = isEdit ? "UPDATE SanPham SET Hang=?, TenSP=?, SoLuong=?, Gia=? WHERE MaSP=?" : "INSERT INTO SanPham VALUES(?,?,?,?,?)";
                PreparedStatement ps = conn.prepareStatement(sql);

                ps.setString(1, cbHang.getSelectedItem().toString());
                if (isEdit) {
                    ps.setString(2, txtName.getText().trim());
                    ps.setInt(3, Integer.parseInt(txtQty.getText().trim()));
                    ps.setDouble(4, Double.parseDouble(txtPrice.getText().trim()));
                    ps.setString(5, txtId.getText().trim());
                } else {
                    ps.setString(2, txtId.getText().trim().toUpperCase());
                    ps.setString(3, txtName.getText().trim());
                    ps.setInt(4, Integer.parseInt(txtQty.getText().trim()));
                    ps.setDouble(5, Double.parseDouble(txtPrice.getText().trim()));
                }
                ps.executeUpdate(); loadDataFromSQL(); dialog.dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Lỗi định dạng số hoặc trùng mã sản phẩm!"); }
        });
        dialog.setVisible(true);
    }

    private void refreshTable(String keyword) {
        tableModel.setRowCount(0); int stt = 1;
        for (Object[] row : originalData) {
            String hang = row[0].toString(), maSp = row[1].toString().toLowerCase(), tenSp = row[2].toString().toLowerCase();
            if (keyword == null || tenSp.contains(keyword) || maSp.contains(keyword)) {
                tableModel.addRow(new Object[]{stt++, hang, row[1], row[2], row[3], formatTien.format(row[4])});
            }
        }
    }
}