package com.gundam.view;

import com.gundam.dao.TaiKhoanDAO;
import com.gundam.model.TaiKhoan;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {
    private JTextField txtUser, txtName;
    private JPasswordField txtPass; // Chuyển sang password field tăng tính bảo mật hiển thị
    private JButton btnAction, btnSwitch;
    private JLabel lblTitle, lblName;
    private boolean isLoginMode = true;
    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO(); // Tương tác qua tầng DAO mvc

    public LoginFrame() {
        setTitle("HỆ THỐNG GUNDAM STORE");
        setSize(400, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(41, 128, 185), getWidth(), getHeight(), new Color(142, 68, 173));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);
        add(mainPanel);

        lblTitle = new JLabel("Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBounds(50, 40, 300, 50);
        mainPanel.add(lblTitle);

        txtUser = createRoundTextField("Username");
        txtUser.setBounds(50, 130, 300, 45);
        mainPanel.add(txtUser);

        lblName = new JLabel("Họ tên khách hàng:");
        lblName.setForeground(Color.WHITE);
        lblName.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblName.setBounds(55, 185, 200, 20);
        lblName.setVisible(false);
        mainPanel.add(lblName);

        txtName = createRoundTextField("Full Name");
        txtName.setBounds(50, 210, 300, 45);
        txtName.setVisible(false);
        mainPanel.add(txtName);

        // Khởi tạo ô nhập mật khẩu mã hóa hiển thị nâng cao bảo mật
        txtPass = createRoundPasswordField("Password");
        txtPass.setBounds(50, 210, 300, 45);
        mainPanel.add(txtPass);

        btnAction = new JButton("Login") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 80));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        styleButton(btnAction, new Rectangle(50, 370, 300, 45), 16, Font.BOLD);
        mainPanel.add(btnAction);

        btnSwitch = new JButton("Don't have an account? Register");
        styleButton(btnSwitch, new Rectangle(50, 430, 300, 25), 12, Font.PLAIN);
        mainPanel.add(btnSwitch);

        btnSwitch.addActionListener(e -> {
            isLoginMode = !isLoginMode;
            lblTitle.setText(isLoginMode ? "Login" : "Register");
            btnAction.setText(isLoginMode ? "Login" : "Register");
            btnSwitch.setText(isLoginMode ? "Don't have an account? Register" : "Already have an account? Login");

            lblName.setVisible(!isLoginMode);
            txtName.setVisible(!isLoginMode);
            txtPass.setBounds(50, isLoginMode ? 210 : 290, 300, 45);
            mainPanel.repaint();
        });

        btnAction.addActionListener(e -> {
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();
            String fullName = txtName.getText().trim();

            if (username.isEmpty() || username.equals("Username") ||
                    password.isEmpty() || password.equals("Password") ||
                    (!isLoginMode && (fullName.isEmpty() || fullName.equals("Full Name")))) {
                JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!");
                return;
            }

            if (isLoginMode) {
                executeLogin(username, password);
            } else {
                executeRegister(username, fullName, password);
            }
        });
    }

    private void styleButton(JButton btn, Rectangle bounds, int size, int style) {
        btn.setBounds(bounds);
        btn.setFont(new Font("SansSerif", style, size));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void executeLogin(String u, String p) {
        TaiKhoan tk = taiKhoanDAO.checkLogin(u, p);
        if (tk != null) {
            JOptionPane.showMessageDialog(this, "Đăng nhập thành công! Quyền: " + tk.getRole());
            new HomeFrame(tk.getRole()).setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Tài khoản hoặc mật khẩu không đúng!");
        }
    }

    private void executeRegister(String u, String name, String p) {
        if (taiKhoanDAO.isUsernameExists(u)) {
            JOptionPane.showMessageDialog(this, "Tài khoản này đã tồn tại!");
            return;
        }

        TaiKhoan newAccount = new TaiKhoan(u, name, p, "User");
        if (taiKhoanDAO.registerAccount(newAccount)) {
            JOptionPane.showMessageDialog(this, "Đăng ký thành công!");
            btnSwitch.doClick();
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi đăng ký hệ thống!");
        }
    }

    private JTextField createRoundTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tf.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        tf.setText(placeholder);

        tf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (tf.getText().equals(placeholder)) tf.setText("");
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (tf.getText().isEmpty()) tf.setText(placeholder);
            }
        });
        return tf;
    }

    private JPasswordField createRoundPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 50));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 25, 25));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pf.setOpaque(false);
        pf.setForeground(Color.WHITE);
        pf.setCaretColor(Color.WHITE);
        pf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        pf.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Cấu hình hiển thị chữ trơn ban đầu khi chưa nhập liệu
        pf.setEchoChar((char) 0);
        pf.setText(placeholder);

        pf.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                String pass = new String(pf.getPassword());
                if (pass.equals(placeholder)) {
                    pf.setText("");
                    pf.setEchoChar('•'); // Bật lại tính năng che giấu ký tự bảo mật dấu chấm khi bắt đầu gõ
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                String pass = new String(pf.getPassword());
                if (pass.isEmpty()) {
                    pf.setEchoChar((char) 0); // Tắt ẩn ký tự để hiện lại chữ placeholder tĩnh
                    pf.setText(placeholder);
                }
            }
        });
        return pf;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}