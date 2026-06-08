package com.wzry.render;

import com.wzry.config.GameConfig;
import com.wzry.ui.ShopRenderer;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class GoldEffectManager {
    private static class GoldEffect {
        final double worldX;
        final double worldY;
        final int amount;
        long remainingMs;
        final long totalMs = 750;
        double progress;

        GoldEffect(double worldX, double worldY, int amount) {
            this.worldX = worldX;
            this.worldY = worldY;
            this.amount = amount;
            this.remainingMs = totalMs;
        }
    }

    private final CopyOnWriteArrayList<GoldEffect> effects = new CopyOnWriteArrayList<>();

    public void spawn(double worldX, double worldY, int amount) {
        if (amount <= 0) {
            return;
        }
        effects.add(new GoldEffect(worldX, worldY, amount));
    }

    public void tick(long deltaMs) {
        Iterator<GoldEffect> it = effects.iterator();
        while (it.hasNext()) {
            GoldEffect e = it.next();
            e.remainingMs -= deltaMs;
            e.progress = 1.0 - (double) e.remainingMs / e.totalMs;
            if (e.remainingMs <= 0) {
                effects.remove(e);
            }
        }
    }

    public void clear() {
        effects.clear();
    }

    public void draw(Graphics2D g) {
        Point2D goldTarget = ShopRenderer.goldIconScreenPoint();
        g.setFont(new Font("Arial", Font.BOLD, 15));

        for (GoldEffect e : effects) {
            float alpha = Math.min(1f, e.remainingMs / 300f);
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            Point2D start = IsometricMath.worldToScreen(e.worldX, e.worldY);
            double sx = start.getX() + (goldTarget.getX() - start.getX()) * e.progress;
            double sy = start.getY() - 20 + (goldTarget.getY() - (start.getY() - 20)) * e.progress;

            g.setColor(new Color(255, 200, 40));
            g.fillOval((int) sx - 6, (int) sy - 4, 12, 8);
            g.setColor(new Color(255, 230, 80));
            g.drawOval((int) sx - 8, (int) sy - 6, 16, 12);

            if (e.progress < 0.45) {
                String text = "+" + e.amount;
                int tw = g.getFontMetrics().stringWidth(text);
                g.setColor(new Color(0, 0, 0, 160));
                g.drawString(text, (int) start.getX() - tw / 2 + 1, (int) start.getY() - 34);
                g.setColor(new Color(255, 215, 0));
                g.drawString(text, (int) start.getX() - tw / 2, (int) start.getY() - 35);
            }

            g.setComposite(old);
        }
    }
}
