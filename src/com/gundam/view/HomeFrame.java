package com.gundam.view;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.net.URL;

public class HomeFrame extends JFrame {
    private final JPanel mainPanel;
    private final String userRole;

    public HomeFrame(String userRole) {
        this.userRole = userRole;
        setTitle("ỨNG DỤNG QUẢN LÝ BÁN HÀNG");
        setSize(1100, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout());
        add(mainPanel);
        showHomeDashboard();
    }

    public HomeFrame() { this("Admin"); }
    public String getUserRole() { return this.userRole; }

    // Hàm bổ sung giúp các Panel con lấy được panel chính để đổi giao diện
    public JPanel getMainPanel() { return this.mainPanel; }

    public void showHomeDashboard() {
        mainPanel.removeAll();
        boolean isAdmin = "Admin".equalsIgnoreCase(userRole);

        JPanel dashboard = new JPanel(new GridLayout(isAdmin ? 2 : 1, 3, 25, 25));
        dashboard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        dashboard.setBackground(new Color(240, 240, 240));

        GundamButton btnProduct = new GundamButton("gd1.png", "QUẢN LÝ<br>SẢN PHẨM");
        GundamButton btnSales = new GundamButton("gd2.png", "BÁN HÀNG");
        GundamButton btnOrder = new GundamButton("gd3.png", "QUẢN LÝ<br>ĐƠN HÀNG");

        btnProduct.addMouseListener((SimpleMouseListener) e -> switchToPanel(new ProductPanel(this)));
        btnSales.addMouseListener((SimpleMouseListener) e -> switchToPanel(new SalesPanel(this)));
        btnOrder.addMouseListener((SimpleMouseListener) e -> switchToPanel(new OrderPanel(this)));

        dashboard.add(btnProduct);
        dashboard.add(btnSales);
        dashboard.add(btnOrder);

        if (isAdmin) {
            GundamButton btnThongKe = new GundamButton("gd4.png", "THỐNG KÊ<br>DOANH THU");
            GundamButton btnThanhToan = new GundamButton("gd5.png", "THANH TOÁN");

            btnThongKe.addMouseListener((SimpleMouseListener) e -> switchToPanel(new ThongKePanel(this)));

            // SỬA TẠI ĐÂY: Nhấn nút THANH TOÁN ở ngoài Menu sẽ mở trực tiếp trang QR trống luôn
            btnThanhToan.addMouseListener((SimpleMouseListener) e -> switchToPanel(new ThanhToanPanel(this, 0, 0, "Khách vãng lai")));

            dashboard.add(btnThongKe);
            dashboard.add(btnThanhToan);
            dashboard.add(new JPanel() {{ setOpaque(false); }});
        }

        mainPanel.add(dashboard, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(240, 240, 240));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 40));

        JButton btnLogout = new JButton("ĐĂNG XUẤT");
        btnLogout.addActionListener(e -> { this.dispose(); new LoginFrame().setVisible(true); });
        bottomPanel.add(btnLogout);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        mainPanel.revalidate(); mainPanel.repaint();
    }

    public void switchToPanel(JPanel targetPanel) {
        mainPanel.removeAll();
        mainPanel.add(targetPanel, BorderLayout.CENTER);
        mainPanel.revalidate(); mainPanel.repaint();
    }

    public static class GundamButton extends JPanel {
        private Image bgImg;
        public GundamButton(String path, String text) {
            setLayout(new BorderLayout());
            setBorder(new LineBorder(Color.GRAY, 5));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            URL imgUrl = HomeFrame.class.getResource(path);
            if (imgUrl != null) bgImg = new ImageIcon(imgUrl).getImage();

            String htmlText = "<html><center style='color: white; text-shadow: 2px 2px 2px #000;'>" + text + "</center></html>";
            JLabel label = new JLabel(htmlText, SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 20));
            add(label, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (bgImg != null) g.drawImage(bgImg, 0, 0, getWidth(), getHeight(), this);
        }
    }

    @FunctionalInterface
    interface SimpleMouseListener extends java.awt.event.MouseListener {
        void mouseClicked(MouseEvent e);
        default void mousePressed(MouseEvent e) {}
        default void mouseReleased(MouseEvent e) {}
        default void mouseEntered(MouseEvent e) {}
        default void mouseExited(MouseEvent e) {}
    }
}