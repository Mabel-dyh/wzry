package com.wzry.ui;

import com.wzry.config.GameConfig;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public final class SurrenderButtonRenderer {
    public static final int BTN_W = 96;
    public static final int BTN_H = 32;
    public static final int BTN_X = 16;
    public static final int BTN_Y = GameConfig.WINDOW_HEIGHT - 48;

    private SurrenderButtonRenderer() {}

    public static void draw(Graphics2D g) {
        g.setColor(new Color(120, 40, 40, 220));
        g.fillRoundRect(BTN_X, BTN_Y, BTN_W, BTN_H, 8, 8);
        g.setColor(new Color(220, 90, 90));
        g.drawRoundRect(BTN_X, BTN_Y, BTN_W, BTN_H, 8, 8);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        g.setColor(Color.WHITE);
        g.drawString("我投降", BTN_X + 20, BTN_Y + 21);
    }

    public static boolean hitTest(int x, int y) {
        return new Rectangle(BTN_X, BTN_Y, BTN_W, BTN_H).contains(x, y);
    }
}
