package com.wzry.render;

import com.wzry.combat.AttackType;
import com.wzry.config.GameConfig;
import com.wzry.entity.Entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class DamageIndicator {
    private static class DamageNumber {
        final double worldX;
        final double worldY;
        final int amount;
        final AttackType attackType;
        long remainingMs;
        double floatOffset;

        DamageNumber(double worldX, double worldY, int amount, AttackType attackType) {
            this.worldX = worldX;
            this.worldY = worldY;
            this.amount = amount;
            this.attackType = attackType;
            this.remainingMs = GameConfig.DAMAGE_NUMBER_DURATION_MS;
        }
    }

    private final CopyOnWriteArrayList<DamageNumber> numbers = new CopyOnWriteArrayList<>();

    public void spawn(Entity target, double amount, AttackType attackType) {
        if (target == null || amount <= 0) {
            return;
        }
        numbers.add(new DamageNumber(target.getX(), target.getY(), (int) Math.round(amount), attackType));
    }

    public void tick(long deltaMs) {
        Iterator<DamageNumber> it = numbers.iterator();
        while (it.hasNext()) {
            DamageNumber n = it.next();
            n.remainingMs -= deltaMs;
            n.floatOffset += deltaMs * 0.04;
            if (n.remainingMs <= 0) {
                numbers.remove(n);
            }
        }
    }

    public void clear() {
        numbers.clear();
    }

    public void draw(Graphics2D g) {
        for (DamageNumber n : numbers) {
            float alpha = Math.min(1f, n.remainingMs / 200f);
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            int fontSize = n.attackType.getDamageFontSize();
            g.setFont(new Font("Arial", n.attackType.isSkillHit() ? Font.BOLD : Font.PLAIN, fontSize));
            Point2D foot = IsometricMath.worldToScreen(n.worldX, n.worldY - n.floatOffset);
            String text = "-" + n.amount;
            int tw = g.getFontMetrics().stringWidth(text);
            Color color = n.attackType.getEffectColor();
            if (color == null) {
                color = new Color(255, 220, 60);
            }

            g.setColor(new Color(0, 0, 0, 180));
            g.drawString(text, (int) foot.getX() - tw / 2 + 1, (int) foot.getY() - 28 + 1);
            g.setColor(color);
            g.drawString(text, (int) foot.getX() - tw / 2, (int) foot.getY() - 28);
            g.setComposite(old);
        }
    }
}
