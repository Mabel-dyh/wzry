package com.wzry.ui;

import com.wzry.config.GameConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public final class SettlementRenderer {
    public static final int PANEL_W = 420;
    public static final int PANEL_H = 290;
    public static final int BTN_W = 160;
    public static final int BTN_H = 44;

    private static final Rectangle homeButtonBounds = new Rectangle();

    private SettlementRenderer() {}

    public static void draw(Graphics2D g, boolean playerWon, boolean surrendered, int kills, int deaths) {
        g.setColor(new Color(0, 0, 0, 190));
        g.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);

        int px = (GameConfig.WINDOW_WIDTH - PANEL_W) / 2;
        int py = (GameConfig.WINDOW_HEIGHT - PANEL_H) / 2;

        g.setColor(new Color(25, 30, 48, 240));
        g.fillRoundRect(px, py, PANEL_W, PANEL_H, 16, 16);
        g.setColor(playerWon ? new Color(80, 200, 120) : new Color(220, 80, 80));
        g.drawRoundRect(px, py, PANEL_W, PANEL_H, 16, 16);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 42));
        g.setColor(playerWon ? new Color(100, 255, 150) : new Color(255, 100, 100));
        String title = playerWon ? "游戏胜利" : "游戏失败";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, px + (PANEL_W - tw) / 2, py + 70);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 18));
        g.setColor(new Color(210, 215, 230));
        String subtitle = surrendered ? "你已投降，本局失败" :
                (playerWon ? "成功摧毁敌方水晶！" : "己方水晶被摧毁");
        int sw = g.getFontMetrics().stringWidth(subtitle);
        g.drawString(subtitle, px + (PANEL_W - sw) / 2, py + 110);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 14));
        g.setColor(new Color(160, 170, 190));
        String tip = playerWon ? "恭喜获得胜利" : "再接再厉";
        int tipW = g.getFontMetrics().stringWidth(tip);
        g.drawString(tip, px + (PANEL_W - tipW) / 2, py + 140);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        g.setColor(new Color(220, 225, 240));
        String stats = String.format("本局战绩：击杀 %d  |  死亡 %d  （已写入战斗日志）", kills, deaths);
        int stW = g.getFontMetrics().stringWidth(stats);
        g.drawString(stats, px + (PANEL_W - stW) / 2, py + 168);

        int btnX = px + (PANEL_W - BTN_W) / 2;
        int btnY = py + PANEL_H - 70;
        homeButtonBounds.setBounds(btnX, btnY, BTN_W, BTN_H);

        g.setColor(new Color(60, 130, 220));
        g.fillRoundRect(btnX, btnY, BTN_W, BTN_H, 10, 10);
        g.setColor(new Color(130, 180, 255));
        g.drawRoundRect(btnX, btnY, BTN_W, BTN_H, 10, 10);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        g.setColor(Color.WHITE);
        String btnText = "返回首页";
        int bw = g.getFontMetrics().stringWidth(btnText);
        g.drawString(btnText, btnX + (BTN_W - bw) / 2, btnY + 29);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g.setColor(new Color(180, 185, 200));
        String hint = "或按 R 键返回首页";
        int hw = g.getFontMetrics().stringWidth(hint);
        g.drawString(hint, px + (PANEL_W - hw) / 2, py + PANEL_H - 18);
    }

    public static boolean hitHomeButton(int x, int y) {
        return homeButtonBounds.contains(x, y);
    }
}
