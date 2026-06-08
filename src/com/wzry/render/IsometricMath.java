package com.wzry.render;

import com.wzry.config.GameConfig;
import com.wzry.entity.Entity;

import java.awt.geom.Point2D;

public final class IsometricMath {
    private IsometricMath() {}

    public static Point2D worldToScreen(double worldX, double worldY) {
        double sx = GameConfig.ISO_ORIGIN_X + (worldX - worldY) * GameConfig.ISO_SCALE_X;
        double sy = GameConfig.ISO_ORIGIN_Y + (worldX + worldY) * GameConfig.ISO_SCALE_Y;
        return new Point2D.Double(sx, sy);
    }

    public static Point2D footPosition(Entity entity) {
        return worldToScreen(entity.getX(), entity.getY());
    }

    public static double depthKey(Entity entity) {
        return entity.getX() + entity.getY();
    }

    /** 越靠"前"（屏幕下方）越大，增强透视感 */
    public static double depthScale(Entity entity) {
        double depth = depthKey(entity);
        return 0.88 + (depth / 1600.0) * 0.22;
    }

    public static int liftOffset(Entity entity) {
        return switch (entity.getType()) {
            case CRYSTAL -> 28;
            case TOWER -> 36;
            case HERO -> 8;
            case MINION -> 4;
        };
    }

    public static int pedestalHeight(Entity entity) {
        return switch (entity.getType()) {
            case CRYSTAL -> 22;
            case TOWER -> 32;
            default -> 0;
        };
    }
}
