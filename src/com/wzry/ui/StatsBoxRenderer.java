package com.wzry.ui;

import com.wzry.config.GameConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class StatsBoxRenderer {
    public static final int BOX_W = 118;
    public static final int BOX_H = ShopRenderer.GOLD_BOX_H;
    public static final int GAP = 8;
    public static final int BOX_X = ShopRenderer.PANEL_X - GAP - BOX_W;
    public static final int BOX_Y = ShopRenderer.PANEL_Y;

    private StatsBoxRenderer() {}

    public static void draw(Graphics2D g, int kills, int deaths) {
        g.setColor(new Color(20, 24, 36, 210));
        g.fillRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 10, 10);
        g.setColor(new Color(120, 180, 255));
        g.drawRoundRect(BOX_X, BOX_Y, BOX_W, BOX_H, 10, 10);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        g.setColor(new Color(210, 220, 240));
        g.drawString("战绩", BOX_X + 10, BOX_Y + 16);

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(new Color(255, 210, 80));
        g.drawString(String.valueOf(kills), BOX_X + 46, BOX_Y + 17);
        g.setColor(new Color(180, 190, 210));
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 12));
        g.drawString("/", BOX_X + 58, BOX_Y + 17);

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(new Color(255, 120, 120));
        g.drawString(String.valueOf(deaths), BOX_X + 66, BOX_Y + 17);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        g.setColor(new Color(150, 160, 180));
        g.drawString("击杀/死亡", BOX_X + 10, BOX_Y + 32);
    }
}
