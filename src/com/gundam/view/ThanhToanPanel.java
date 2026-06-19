package com.gundam.view;

import java.awt.*;
import javax.swing.*;
import java.text.DecimalFormat;

public class ThanhToanPanel extends JPanel {

    public ThanhToanPanel(HomeFrame mainFrame, int maHD, double soTien, String tenKhach) {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(new Color(240, 240, 240));

        // Tiêu đề phía trên cùng giống ảnh mẫu
        JLabel lblTitle = new JLabel("Tạo Hóa Đơn & Thanh Toán", JLabel.LEFT);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        // Vùng nội dung chính chia đôi: Trái (Thông tin) - Phải (QR Code)
        JPanel pnlBody = new JPanel(new GridLayout(1, 2, 15, 0));
        pnlBody.setOpaque(false);

        DecimalFormat formatTien = new DecimalFormat("#,###");

        // KHỐI BÊN TRÁI: KHÁCH HÀNG & PAYMENT INFO
        JPanel pnlLeft = new JPanel(new BorderLayout(0, 15));
        pnlLeft.setOpaque(false);

        // Khối con 1: Khách hàng info
        JPanel pnlKhachHangInfo = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlKhachHangInfo.setBorder(BorderFactory.createTitledBorder("Khách hàng info"));
        pnlKhachHangInfo.setBackground(Color.WHITE);
        JLabel lblNameTitle = new JLabel(" Tên khách hàng:");
        lblNameTitle.setFont(new Font("Arial", Font.PLAIN, 13));
        JLabel lblNameValue = new JLabel("  " + tenKhach);
        lblNameValue.setFont(new Font("Arial", Font.BOLD, 14));
        pnlKhachHangInfo.add(lblNameTitle);
        pnlKhachHangInfo.add(lblNameValue);

        // Khối con 2: Payment Info
        JPanel pnlPaymentInfo = new JPanel(new GridLayout(5, 2, 10, 10));
        pnlPaymentInfo.setBorder(BorderFactory.createTitledBorder("Payment Info"));
        pnlPaymentInfo.setBackground(Color.WHITE);

        pnlPaymentInfo.add(new JLabel(" Mã Hóa Đơn:"));
        pnlPaymentInfo.add(new JLabel(maHD == 0 ? "Mới tạo" : "HD" + maHD, JLabel.RIGHT));

        pnlPaymentInfo.add(new JLabel(" Phương thức:"));
        pnlPaymentInfo.add(new JLabel("Chuyển khoản", JLabel.RIGHT));

        pnlPaymentInfo.add(new JLabel(" Trạng thái:"));
        pnlPaymentInfo.add(new JLabel("Chờ quét mã", JLabel.RIGHT));

        pnlPaymentInfo.add(new JLabel(" Giảm giá:"));
        pnlPaymentInfo.add(new JLabel("0 VND", JLabel.RIGHT));

        JLabel lblTongTienTitle = new JLabel(" TỔNG TIỀN:");
        lblTongTienTitle.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel lblTongTienValue = new JLabel(formatTien.format(soTien) + " VND ", JLabel.RIGHT);
        lblTongTienValue.setFont(new Font("Arial", Font.BOLD, 15));
        lblTongTienValue.setForeground(Color.RED);
        pnlPaymentInfo.add(lblTongTienTitle);
        pnlPaymentInfo.add(lblTongTienValue);

        pnlLeft.add(pnlKhachHangInfo, BorderLayout.NORTH);
        pnlLeft.add(pnlPaymentInfo, BorderLayout.CENTER);
        pnlBody.add(pnlLeft);

        // KHỐI BÊN PHẢI: QUÉT MÃ QR NGÂN HÀNG
        JPanel pnlRightQR = new JPanel(new BorderLayout(0, 10));
        pnlRightQR.setBorder(BorderFactory.createTitledBorder("Quét mã QR để thanh toán"));
        pnlRightQR.setBackground(Color.WHITE);

        // Radio button giả lập lựa chọn phương thức giống mẫu
        JPanel pnlRadio = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlRadio.setOpaque(false);
        JRadioButton radCK = new JRadioButton("Chuyển Khoản Ngân Hàng", true);
        radCK.setEnabled(false); // Khóa cố định hiển thị
        pnlRadio.add(radCK);
        pnlRightQR.add(pnlRadio, BorderLayout.NORTH);

        // Hiển thị file ảnh QR.png nằm cùng gói thư mục với class này
        JLabel lblQRImg = new JLabel("", JLabel.CENTER);
        try {
            java.net.URL imgUrl = getClass().getResource("QR.png");
            if (imgUrl != null) {
                lblQRImg.setIcon(new ImageIcon(imgUrl));
            } else {
                lblQRImg.setText("Không tìm thấy file QR.png trong thư mục!");
                lblQRImg.setForeground(Color.GRAY);
            }
        } catch (Exception e) {
            lblQRImg.setText("Lỗi nạp hình ảnh QR");
        }
        pnlRightQR.add(lblQRImg, BorderLayout.CENTER);
        pnlBody.add(pnlRightQR);

        add(pnlBody, BorderLayout.CENTER);

        // DƯỚI CÙNG: Nút quay lại màn hình chính điều hướng ứng dụng
        JButton btnBack = new JButton("QUAY LẠI MÀN HÌNH CHÍNH");
        btnBack.setFont(new Font("Arial", Font.BOLD, 14));
        btnBack.setPreferredSize(new Dimension(0, 45));
        btnBack.setBackground(new Color(40, 167, 69));
        btnBack.setForeground(Color.WHITE);
        btnBack.addActionListener(e -> mainFrame.showHomeDashboard());
        add(btnBack, BorderLayout.SOUTH);
    }
}