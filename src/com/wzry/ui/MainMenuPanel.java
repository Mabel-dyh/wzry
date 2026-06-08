package com.wzry.ui;

import com.wzry.config.GameConfig;
import com.wzry.db.UserSession;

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

public class MainMenuPanel extends javax.swing.JPanel {
    private static final int BTN_W = 220;
    private static final int BTN_H = 50;

    private final Rectangle rulesBtn = new Rectangle();
    private final Rectangle startBtn = new Rectangle();
    private final Rectangle historyBtn = new Rectangle();
    private final Rectangle logoutBtn = new Rectangle();
    private final Rectangle backBtn = new Rectangle();

    private boolean showingRules = false;
    private Runnable onStart;
    private Runnable onShowRules;
    private Runnable onShowHistory;
    private Runnable onLogout;

    public MainMenuPanel() {
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                if (showingRules) {
                    if (backBtn.contains(e.getX(), e.getY())) {
                        showingRules = false;
                        repaint();
                    }
                    return;
                }
                if (rulesBtn.contains(e.getX(), e.getY())) {
                    showingRules = true;
                    if (onShowRules != null) {
                        onShowRules.run();
                    }
                    repaint();
                } else if (startBtn.contains(e.getX(), e.getY()) && onStart != null) {
                    onStart.run();
                } else if (historyBtn.contains(e.getX(), e.getY()) && onShowHistory != null) {
                    onShowHistory.run();
                } else if (logoutBtn.contains(e.getX(), e.getY()) && onLogout != null) {
                    onLogout.run();
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean hover = rulesBtn.contains(e.getX(), e.getY())
                        || startBtn.contains(e.getX(), e.getY())
                        || historyBtn.contains(e.getX(), e.getY())
                        || logoutBtn.contains(e.getX(), e.getY())
                        || (showingRules && backBtn.contains(e.getX(), e.getY()));
                setCursor(hover ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    public void setOnShowHistory(Runnable onShowHistory) {
        this.onShowHistory = onShowHistory;
    }

    public void setOnLogout(Runnable onLogout) {
        this.onLogout = onLogout;
    }

    public void setOnStart(Runnable onStart) {
        this.onStart = onStart;
    }

    public void setOnShowRules(Runnable onShowRules) {
        this.onShowRules = onShowRules;
    }

    public void showMenu() {
        showingRules = false;
        repaint();
    }

    public void refreshWelcome() {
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

        if (showingRules) {
            drawRules(g2);
        } else {
            drawMainMenu(g2);
        }
    }

    private void drawMainMenu(Graphics2D g2) {
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 40));
        g2.setColor(new Color(240, 245, 255));
        String title = "王者荣耀 1v1";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (getWidth() - tw) / 2, 120);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        g2.setColor(new Color(170, 180, 210));
        String sub = "墨家机关道 · 横版峡谷对战";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, (getWidth() - sw) / 2, 155);

        int cx = (getWidth() - BTN_W) / 2;
        int rulesY = 250;
        int startY = 320;
        int historyY = 390;
        int logoutY = 460;

        if (UserSession.isLoggedIn()) {
            g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
            g2.setColor(new Color(180, 200, 230));
            String welcome = "欢迎，" + UserSession.getCurrentUser().getUsername();
            int ww = g2.getFontMetrics().stringWidth(welcome);
            g2.drawString(welcome, (getWidth() - ww) / 2, 210);
        }

        drawButton(g2, "游戏说明", cx, rulesY, rulesBtn, new Color(50, 90, 160));
        drawButton(g2, "开始体验", cx, startY, startBtn, new Color(50, 140, 90));
        drawButton(g2, "战斗日志", cx, historyY, historyBtn, new Color(90, 70, 150));
        drawButton(g2, "退出登录", cx, logoutY, logoutBtn, new Color(120, 70, 70));
    }

    private void drawRules(Graphics2D g2) {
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
        g2.drawString("游戏规则说明", px + 24, py + 40);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 15));
        g2.setColor(new Color(210, 215, 230));
        String[] lines = {
                "【目标】摧毁敌方水晶即可获胜，己方水晶被毁则失败。",
                "",
                "【操作】A/D 沿路移动，W/S 横向移动，J 普攻，K 技能，B 回城（3秒读条）。",
                "",
                "【推进】必须先拆外塔，再拆二塔，最后才能攻击水晶。",
                "",
                "【小兵】开局即有一波小兵，之后每 30 秒双方各出 3 个小兵。",
                "",
                "【金币】击杀小兵/英雄/防御塔获得金币，右上装备库点击购买。",
                "",
                "【英雄】法师技能高、射手普攻高、战士较均衡；物防/法防分别减免伤害。",
                "",
                "【其他】英雄死亡 10 秒复活；水晶附近自动回血；可随时点击「我投降」。"
        };
        int y = py + 75;
        for (String line : lines) {
            g2.drawString(line, px + 24, y);
            y += 24;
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

    private void drawButton(Graphics2D g2, String text, int x, int y, Rectangle bounds, Color color) {
        bounds.setBounds(x, y, BTN_W, BTN_H);
        g2.setColor(color);
        g2.fillRoundRect(x, y, BTN_W, BTN_H, 12, 12);
        g2.setColor(color.brighter());
        g2.drawRoundRect(x, y, BTN_W, BTN_H, 12, 12);
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 20));
        g2.setColor(Color.WHITE);
        int tw = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, x + (BTN_W - tw) / 2, y + 33);
    }
}
