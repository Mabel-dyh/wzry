package com.wzry.ui;

import com.wzry.config.GameConfig;
import com.wzry.entity.Hero;
import com.wzry.equipment.Equipment;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Point2D;
import java.util.EnumMap;
import java.util.Map;

public final class ShopRenderer {
    public static final int PANEL_W = 200;
    public static final int PANEL_X = GameConfig.WINDOW_WIDTH - PANEL_W - 12;
    public static final int PANEL_Y = 12;
    public static final int GOLD_BOX_H = 38;
    public static final int ITEM_H = 38;
    public static final int ITEM_GAP = 4;

    private static final Map<Equipment, Rectangle> ITEM_BOUNDS = new EnumMap<>(Equipment.class);

    private ShopRenderer() {}

    public static Point2D goldIconScreenPoint() {
        return new Point2D.Double(PANEL_X + PANEL_W - 24, PANEL_Y + GOLD_BOX_H / 2.0);
    }

    public static void draw(Graphics2D g, int gold, Hero player) {
        ITEM_BOUNDS.clear();
        int y = PANEL_Y;

        g.setColor(new Color(20, 24, 36, 210));
        g.fillRoundRect(PANEL_X, y, PANEL_W, GOLD_BOX_H, 10, 10);
        g.setColor(new Color(255, 200, 60));
        g.drawRoundRect(PANEL_X, y, PANEL_W, GOLD_BOX_H, 10, 10);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g.setColor(new Color(255, 215, 0));
        g.drawString("金币", PANEL_X + 12, y + 25);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        String goldText = String.valueOf(gold);
        int tw = g.getFontMetrics().stringWidth(goldText);
        g.drawString(goldText, PANEL_X + PANEL_W - tw - 12, y + 26);

        y += GOLD_BOX_H + 8;
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 13));
        g.setColor(new Color(200, 210, 230));
        g.drawString("装备库", PANEL_X + 8, y + 14);
        y += 22;

        int shopBottom = y + Equipment.values().length * (ITEM_H + ITEM_GAP);
        g.setColor(new Color(20, 24, 36, 200));
        g.fillRoundRect(PANEL_X, y - 6, PANEL_W, shopBottom - y + 12, 10, 10);
        g.setColor(new Color(80, 90, 120));
        g.drawRoundRect(PANEL_X, y - 6, PANEL_W, shopBottom - y + 12, 10, 10);

        for (Equipment eq : Equipment.values()) {
            drawItem(g, eq, player, gold, PANEL_X + 6, y, PANEL_W - 12, ITEM_H);
            ITEM_BOUNDS.put(eq, new Rectangle(PANEL_X + 6, y, PANEL_W - 12, ITEM_H));
            y += ITEM_H + ITEM_GAP;
        }
    }

    private static void drawItem(Graphics2D g, Equipment eq, Hero player, int gold, int x, int y, int w, int h) {
        boolean owned = player.owns(eq);
        boolean canAfford = gold >= eq.getCost();

        g.setColor(owned ? new Color(45, 55, 45, 220) : new Color(35, 42, 58, 220));
        g.fillRoundRect(x, y, w, h, 8, 8);

        if (owned) {
            g.setColor(new Color(100, 180, 100));
        } else if (canAfford) {
            g.setColor(new Color(90, 130, 200));
        } else {
            g.setColor(new Color(70, 75, 85));
        }
        g.drawRoundRect(x, y, w, h, 8, 8);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 12));
        g.setColor(owned ? new Color(140, 220, 140) : Color.WHITE);
        g.drawString(eq.getName(), x + 8, y + 15);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        g.setColor(new Color(180, 190, 210));
        g.drawString(eq.getEffectText(), x + 8, y + 28);

        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.setColor(new Color(255, 210, 80));
        String price = owned ? "已拥有" : eq.getCost() + "g";
        int pw = g.getFontMetrics().stringWidth(price);
        g.drawString(price, x + w - pw - 8, y + 20);
    }

    public static Equipment hitTest(int mouseX, int mouseY) {
        for (Map.Entry<Equipment, Rectangle> entry : ITEM_BOUNDS.entrySet()) {
            if (entry.getValue().contains(mouseX, mouseY)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
