package com.wzry.ui;

import com.wzry.config.GameConfig;
import com.wzry.db.User;
import com.wzry.db.UserDao;
import com.wzry.db.UserSession;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.util.function.Consumer;

public class AuthPanel extends JPanel {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);
    private final JLabel titleLabel = new JLabel("用户登录", JLabel.CENTER);
    private final JLabel confirmLabel = new JLabel("确认密码:");
    private final JButton primaryBtn = new JButton("登录");
    private final JButton switchBtn = new JButton("没有账号？注册");
    private final Consumer<User> onAuthenticated;

    private boolean registerMode;

    public AuthPanel(Consumer<User> onAuthenticated) {
        this.onAuthenticated = onAuthenticated;
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setLayout(new GridBagLayout());
        setOpaque(true);

        titleLabel.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        titleLabel.setForeground(new Color(230, 235, 255));

        Font fieldFont = new Font("Microsoft YaHei", Font.PLAIN, 16);
        usernameField.setFont(fieldFont);
        passwordField.setFont(fieldFont);
        confirmField.setFont(fieldFont);

        styleButton(primaryBtn, new Color(60, 130, 220));
        styleButton(switchBtn, new Color(70, 90, 130));

        primaryBtn.addActionListener(e -> submit());
        switchBtn.addActionListener(e -> toggleMode());
        passwordField.addActionListener(e -> submit());
        confirmField.addActionListener(e -> submit());

        rebuildForm();
    }

    private void styleButton(JButton button, Color bg) {
        button.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(bg);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    private void rebuildForm() {
        removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.insets = new Insets(8, 8, 24, 8);
        add(titleLabel, c);

        c.gridwidth = 1;
        c.anchor = GridBagConstraints.EAST;
        c.gridy = 1;
        add(label("用户名:"), c);
        c.gridy = 2;
        add(label("密码:"), c);

        c.gridy = 3;
        if (registerMode) {
            add(confirmLabel, c);
        }

        c.anchor = GridBagConstraints.WEST;
        c.gridx = 1;
        c.gridy = 1;
        add(usernameField, c);
        c.gridy = 2;
        add(passwordField, c);
        if (registerMode) {
            c.gridy = 3;
            add(confirmField, c);
        }

        c.gridx = 0;
        c.gridy = registerMode ? 4 : 3;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(20, 120, 8, 120);
        add(primaryBtn, c);

        c.gridy = registerMode ? 5 : 4;
        c.insets = new Insets(8, 120, 8, 120);
        add(switchBtn, c);

        confirmField.setVisible(registerMode);
        confirmLabel.setVisible(registerMode);
        revalidate();
        repaint();
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        label.setForeground(new Color(210, 215, 230));
        return label;
    }

    private void toggleMode() {
        registerMode = !registerMode;
        titleLabel.setText(registerMode ? "用户注册" : "用户登录");
        primaryBtn.setText(registerMode ? "注册" : "登录");
        switchBtn.setText(registerMode ? "已有账号？登录" : "没有账号？注册");
        rebuildForm();
    }

    private void submit() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入用户名和密码", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (registerMode) {
            register(username, password);
        } else {
            login(username, password);
        }
    }

    private void login(String username, String password) {
        try {
            var userOpt = UserDao.login(username, password);
            if (userOpt.isEmpty()) {
                JOptionPane.showMessageDialog(this, "用户名或密码错误", "登录失败", JOptionPane.ERROR_MESSAGE);
                return;
            }
            User user = userOpt.get();
            UserSession.login(user);
            onAuthenticated.accept(user);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "数据库错误: " + e.getMessage(), "登录失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void register(String username, String password) {
        String confirm = new String(confirmField.getPassword());
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "两次输入的密码不一致", "注册失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "密码长度至少 4 位", "注册失败", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            UserDao.register(username, password);
            JOptionPane.showMessageDialog(this, "注册成功，请登录", "提示", JOptionPane.INFORMATION_MESSAGE);
            if (registerMode) {
                toggleMode();
            }
            usernameField.setText(username);
            passwordField.setText("");
            confirmField.setText("");
        } catch (SQLException e) {
            String msg = e.getMessage() != null && e.getMessage().contains("已存在")
                    ? "用户名已存在" : "注册失败: " + e.getMessage();
            JOptionPane.showMessageDialog(this, msg, "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void resetFields() {
        usernameField.setText("");
        passwordField.setText("");
        confirmField.setText("");
        registerMode = false;
        titleLabel.setText("用户登录");
        primaryBtn.setText("登录");
        switchBtn.setText("没有账号？注册");
        rebuildForm();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint bg = new GradientPaint(0, 0, new Color(20, 30, 55), 0, getHeight(), new Color(10, 15, 28));
        g2.setPaint(bg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 34));
        g2.setColor(new Color(240, 245, 255));
        String title = "王者荣耀 1v1";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (getWidth() - tw) / 2, 80);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        g2.setColor(new Color(170, 180, 210));
        String sub = "请先登录后再开始游戏";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, (getWidth() - sw) / 2, 110);
    }
}
