package com.wzry.map;

import com.wzry.config.GameConfig;
import com.wzry.entity.Entity;

/**
 * 横版地图：逻辑坐标以 worldX（沿路）/ worldY（横向宽度）表示。
 * 蓝方在左，红方在右，中路沿 worldX 延伸。
 */
public final class MapLayout {
    private MapLayout() {}

    public static final double LANE_CENTER_Y = 350;

    public static final double WORLD_MIN_X = 60;
    public static final double WORLD_MAX_X = 1140;
    public static final double WORLD_MIN_Y = 285;
    public static final double WORLD_MAX_Y = 415;

    public static final double BLUE_CRYSTAL_X = 90;
    public static final double BLUE_CRYSTAL_Y = LANE_CENTER_Y;
    public static final double BLUE_INNER_TOWER_X = 210;
    public static final double BLUE_INNER_TOWER_Y = LANE_CENTER_Y;
    public static final double BLUE_OUTER_TOWER_X = 340;
    public static final double BLUE_OUTER_TOWER_Y = LANE_CENTER_Y;
    public static final double BLUE_HERO_SPAWN_X = 260;
    public static final double BLUE_HERO_SPAWN_Y = LANE_CENTER_Y + 25;
    public static final double BLUE_MINION_SPAWN_X = 130;
    public static final double BLUE_MINION_SPAWN_Y = LANE_CENTER_Y;

    public static final double RED_CRYSTAL_X = 1110;
    public static final double RED_CRYSTAL_Y = LANE_CENTER_Y;
    public static final double RED_INNER_TOWER_X = 990;
    public static final double RED_INNER_TOWER_Y = LANE_CENTER_Y;
    public static final double RED_OUTER_TOWER_X = 860;
    public static final double RED_OUTER_TOWER_Y = LANE_CENTER_Y;
    public static final double RED_HERO_SPAWN_X = 940;
    public static final double RED_HERO_SPAWN_Y = LANE_CENTER_Y - 25;
    public static final double RED_MINION_SPAWN_X = 1070;
    public static final double RED_MINION_SPAWN_Y = LANE_CENTER_Y;

    public static final double[][] BLUE_PATH = {
            {BLUE_MINION_SPAWN_X, BLUE_MINION_SPAWN_Y},
            {280, LANE_CENTER_Y},
            {450, LANE_CENTER_Y},
            {600, LANE_CENTER_Y},
            {750, LANE_CENTER_Y},
            {920, LANE_CENTER_Y},
            {RED_MINION_SPAWN_X, RED_MINION_SPAWN_Y}
    };

    public static final double[][] RED_PATH = {
            {RED_MINION_SPAWN_X, RED_MINION_SPAWN_Y},
            {920, LANE_CENTER_Y},
            {750, LANE_CENTER_Y},
            {600, LANE_CENTER_Y},
            {450, LANE_CENTER_Y},
            {280, LANE_CENTER_Y},
            {BLUE_MINION_SPAWN_X, BLUE_MINION_SPAWN_Y}
    };

    public static double[] crystalPosition(com.wzry.entity.Team team) {
        if (team == com.wzry.entity.Team.BLUE) {
            return new double[]{BLUE_CRYSTAL_X, BLUE_CRYSTAL_Y};
        }
        return new double[]{RED_CRYSTAL_X, RED_CRYSTAL_Y};
    }

    public static void clampPosition(Entity entity) {
        double margin = entity.getRadius();
        entity.setX(Math.max(WORLD_MIN_X + margin, Math.min(WORLD_MAX_X - margin, entity.getX())));
        entity.setY(Math.max(WORLD_MIN_Y + margin, Math.min(WORLD_MAX_Y - margin, entity.getY())));
    }

    public static double depthKey(double worldX, double worldY) {
        return worldX + worldY;
    }
}
