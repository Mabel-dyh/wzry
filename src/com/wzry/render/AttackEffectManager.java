package com.wzry.render;

import com.wzry.combat.AttackType;
import com.wzry.entity.Entity;
import com.wzry.entity.Team;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.Point2D;
import java.util.Iterator;
import java.util.concurrent.CopyOnWriteArrayList;

public class AttackEffectManager {
    private static class AttackEffect {
        final AttackType type;
        final Team attackerTeam;
        final double fromX;
        final double fromY;
        final double toX;
        final double toY;
        long remainingMs;
        final long totalMs;

        AttackEffect(AttackType type, Team team, Entity attacker, Entity target) {
            this.type = type;
            this.attackerTeam = team;
            this.fromX = attacker.getX();
            this.fromY = attacker.getY();
            this.toX = target.getX();
            this.toY = target.getY();
            this.totalMs = type.getEffectDurationMs();
            this.remainingMs = totalMs;
        }
    }

    private final CopyOnWriteArrayList<AttackEffect> effects = new CopyOnWriteArrayList<>();

    public void spawn(Entity attacker, Entity target, AttackType type) {
        if (attacker == null || target == null) {
            return;
        }
        effects.add(new AttackEffect(type, attacker.getTeam(), attacker, target));
    }

    public void tick(long deltaMs) {
        Iterator<AttackEffect> it = effects.iterator();
        while (it.hasNext()) {
            AttackEffect e = it.next();
            e.remainingMs -= deltaMs;
            if (e.remainingMs <= 0) {
                effects.remove(e);
            }
        }
    }

    public void clear() {
        effects.clear();
    }

    public void draw(Graphics2D g) {
        for (AttackEffect e : effects) {
            float progress = 1f - (float) e.remainingMs / e.totalMs;
            float alpha = Math.min(1f, e.remainingMs / (e.totalMs * 0.35f));
            Color base = e.type.colorForTeam(e.attackerTeam);

            Composite oldComposite = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            switch (e.type) {
                case HERO_BASIC -> drawMeleeSlash(g, e, base, progress, 3f, 18);
                case HERO_SKILL -> drawSkillBurst(g, e, base, progress);
                case MINION_BASIC -> drawMeleeSlash(g, e, base, progress, 2f, 10);
                case TOWER -> drawTowerBeam(g, e, base, progress);
            }

            g.setComposite(oldComposite);
        }
    }

    private void drawMeleeSlash(Graphics2D g, AttackEffect e, Color color, float progress, float width, int sparkSize) {
        Point2D from = IsometricMath.worldToScreen(e.fromX, e.fromY);
        Point2D to = IsometricMath.worldToScreen(e.toX, e.toY);
        double mx = from.getX() + (to.getX() - from.getX()) * progress;
        double my = from.getY() + (to.getY() - from.getY()) * progress;

        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.drawLine((int) from.getX(), (int) from.getY() - 12, (int) mx, (int) my - 12);

        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 180));
        g.fillOval((int) to.getX() - sparkSize / 2, (int) to.getY() - 12 - sparkSize / 2, sparkSize, sparkSize / 2);
        g.setStroke(old);
    }

    private void drawSkillBurst(Graphics2D g, AttackEffect e, Color color, float progress) {
        Point2D from = IsometricMath.worldToScreen(e.fromX, e.fromY);
        Point2D to = IsometricMath.worldToScreen(e.toX, e.toY);

        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 160));
        g.drawLine((int) from.getX(), (int) from.getY() - 20, (int) to.getX(), (int) to.getY() - 16);
        g.setStroke(old);

        int baseR = 12 + (int) (progress * 42);
        for (int i = 0; i < 3; i++) {
            int r = baseR - i * 10;
            if (r <= 0) {
                continue;
            }
            int a = 140 - i * 40;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), a));
            g.drawOval((int) to.getX() - r, (int) to.getY() - 16 - r / 2, r * 2, r);
        }
        g.setColor(color);
        g.fillOval((int) to.getX() - 8, (int) to.getY() - 20, 16, 8);
    }

    private void drawTowerBeam(Graphics2D g, AttackEffect e, Color color, float progress) {
        Point2D from = IsometricMath.worldToScreen(e.fromX, e.fromY);
        Point2D to = IsometricMath.worldToScreen(e.toX, e.toY);
        double tx = from.getX() + (to.getX() - from.getX()) * progress;
        double ty = from.getY() + (to.getY() - from.getY()) * progress;

        Stroke old = g.getStroke();
        g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 80));
        g.drawLine((int) from.getX(), (int) from.getY() - 28, (int) tx, (int) ty - 12);

        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(color);
        g.drawLine((int) from.getX(), (int) from.getY() - 28, (int) tx, (int) ty - 12);

        g.setColor(Color.WHITE);
        g.fillOval((int) tx - 5, (int) ty - 17, 10, 5);
        g.setStroke(old);
    }
}
