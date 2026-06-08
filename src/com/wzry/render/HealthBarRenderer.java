package com.wzry.render;

import com.wzry.entity.Entity;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

public final class HealthBarRenderer {
    private HealthBarRenderer() {}

    public static void draw(Graphics2D g, Entity entity) {
        if (!entity.isAlive()) {
            return;
        }
        Point2D foot = IsometricMath.footPosition(entity);
        int barWidth = barWidthFor(entity);
        int barHeight = 5;
        int lift = IsometricMath.liftOffset(entity) + 8;
        int x = (int) foot.getX() - barWidth / 2;
        int y = (int) foot.getY() - lift - 18;
        double ratio = entity.getHp() / entity.getMaxHp();

        g.setColor(new Color(40, 40, 40, 200));
        g.fillRect(x, y, barWidth, barHeight);

        int fillWidth = (int) (barWidth * Math.max(0, Math.min(1, ratio)));
        g.setColor(ratio > 0.3 ? new Color(80, 200, 80) : new Color(220, 60, 60));
        g.fillRect(x, y, fillWidth, barHeight);
        g.setColor(Color.BLACK);
        g.drawRect(x, y, barWidth, barHeight);

        drawHpText(g, entity, (int) foot.getX(), y - 4);
    }

    private static int barWidthFor(Entity entity) {
        return switch (entity.getType()) {
            case CRYSTAL, TOWER -> 56;
            case HERO -> 44;
            case MINION -> 36;
        };
    }

    private static void drawHpText(Graphics2D g, Entity entity, int centerX, int barTopY) {
        g.setFont(new Font("Arial", Font.PLAIN, 11));
        String text = formatHp(entity);
        int tw = g.getFontMetrics().stringWidth(text);
        int tx = centerX - tw / 2;
        int ty = barTopY - 2;

        g.setColor(new Color(0, 0, 0, 160));
        g.drawString(text, tx + 1, ty + 1);
        g.setColor(Color.WHITE);
        g.drawString(text, tx, ty);
    }

    private static String formatHp(Entity entity) {
        return (int) Math.ceil(entity.getHp()) + "/" + (int) entity.getMaxHp();
    }
}
