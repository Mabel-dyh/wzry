package com.wzry.render;

import com.wzry.entity.Entity;
import com.wzry.entity.EntityType;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

public final class EntityRenderer {
    private EntityRenderer() {}

    public static void draw(Graphics2D g, Entity entity) {
        Point2D foot = IsometricMath.footPosition(entity);
        double fx = foot.getX();
        double fy = foot.getY();

        drawShadow(g, fx, fy, entity);
        drawPedestal(g, entity, fx, fy);

        BufferedImage sprite = SpriteLoader.get(entity.getSpriteKey());
        double scale = IsometricMath.depthScale(entity);
        int w = (int) (sprite.getWidth() * scale);
        int h = (int) (sprite.getHeight() * scale);
        int lift = IsometricMath.liftOffset(entity);
        int drawX = (int) fx - w / 2;
        int drawY = (int) fy - h - lift;

        g.drawImage(sprite, drawX, drawY, w, h, null);
    }

    private static void drawShadow(Graphics2D g, double fx, double fy, Entity entity) {
        int rw = switch (entity.getType()) {
            case CRYSTAL -> 36;
            case TOWER -> 30;
            case HERO -> 18;
            case MINION -> 12;
        };
        int rh = rw / 3;
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        g.setColor(Color.BLACK);
        g.fillOval((int) fx - rw / 2, (int) fy - rh / 2, rw, rh);
        g.setComposite(old);
    }

    private static void drawPedestal(Graphics2D g, Entity entity, double fx, double fy) {
        int ph = IsometricMath.pedestalHeight(entity);
        if (ph <= 0) {
            return;
        }
        Color top = entity.getType() == EntityType.CRYSTAL
                ? (entity.getTeam() == com.wzry.entity.Team.BLUE ? new Color(60, 130, 200) : new Color(200, 70, 70))
                : (entity.getTeam() == com.wzry.entity.Team.BLUE ? new Color(50, 90, 160) : new Color(160, 50, 50));
        Color side = top.darker();
        MapRenderer.drawIsoTile(g, entity.getX(), entity.getY(), 22, 12, top, side, ph);
    }
}
