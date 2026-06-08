package com.wzry.ui;

import com.wzry.config.GameConfig;
import com.wzry.db.BattleLogDao;
import com.wzry.db.BattleRecord;
import com.wzry.db.UserSession;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BattleHistoryPanel extends JPanel {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    private final Rectangle backBtn = new Rectangle();
    private final List<String> lines = new ArrayList<>();
    private Runnable onBack;

    public BattleHistoryPanel() {
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                if (backBtn.contains(e.getX(), e.getY()) && onBack != null) {
                    onBack.run();
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                setCursor(backBtn.contains(e.getX(), e.getY())
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                        : Cursor.getDefaultCursor());
            }
        });
    }

    public void setOnBack(Runnable onBack) {
        this.onBack = onBack;
    }

    public void reload() {
        lines.clear();
        if (!UserSession.isLoggedIn()) {
            lines.add("请先登录后查看战斗日志。");
            repaint();
            return;
        }
        try {
            List<BattleRecord> records = BattleLogDao.listRecentByUser(UserSession.getCurrentUser().getId(), 15);
            if (records.isEmpty()) {
                lines.add("暂无战斗记录，完成一局对战后会自动保存。");
            } else {
                for (BattleRecord record : records) {
                    lines.add(String.format("%s  |  击杀 %d  死亡 %d  |  %s",
                            record.getPlayedAt().format(TIME_FMT),
                            record.getKills(),
                            record.getDeaths(),
                            record.getResultLabel()));
                }
            }
        } catch (SQLException e) {
            lines.add("加载战斗日志失败: " + e.getMessage());
            JOptionPane.showMessageDialog(this, e.getMessage(), "数据库错误", JOptionPane.ERROR_MESSAGE);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        GradientPaint bg = new GradientPaint(0, 0, new Color(20, 30, 55), 0, getHeight(), new Color(10, 15, 28));
        g2.setPaint(bg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        int px = 80;
        int py = 50;
        int pw = getWidth() - 160;
        int ph = getHeight() - 130;

        g2.setColor(new Color(20, 26, 42, 230));
        g2.fillRoundRect(px, py, pw, ph, 16, 16);
        g2.setColor(new Color(90, 120, 180));
        g2.drawRoundRect(px, py, pw, ph, 16, 16);

        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 28));
        g2.setColor(new Color(230, 235, 255));
        String title = "战斗日志";
        g2.drawString(title, px + 24, py + 40);

        if (UserSession.isLoggedIn()) {
            g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
            g2.setColor(new Color(170, 180, 210));
            g2.drawString("当前用户: " + UserSession.getCurrentUser().getUsername(), px + 24, py + 68);
        }

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g2.setColor(new Color(210, 215, 230));
        int y = py + 100;
        for (String line : lines) {
            g2.drawString(line, px + 24, y);
            y += 28;
            if (y > py + ph - 30) {
                break;
            }
        }

        int btnX = (getWidth() - 140) / 2;
        int btnY = getHeight() - 70;
        backBtn.setBounds(btnX, btnY, 140, 44);
        g2.setColor(new Color(60, 130, 220));
        g2.fillRoundRect(btnX, btnY, 140, 44, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g2.drawString("返回", btnX + 52, btnY + 28);
    }
}
