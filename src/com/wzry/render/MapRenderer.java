package com.wzry.render;

import com.wzry.config.GameConfig;
import com.wzry.map.MapLayout;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.Point2D;

public final class MapRenderer {
    private MapRenderer() {}

    public static void draw(Graphics2D g) {
        drawSky(g);
        drawGround(g);
        drawBaseZones(g);
        drawLane(g);
        drawLaneEdges(g);
    }

    private static void drawSky(Graphics2D g) {
        GradientPaint sky = new GradientPaint(
                0, 0, new Color(55, 75, 110),
                0, GameConfig.WINDOW_HEIGHT * 0.45f, new Color(95, 125, 85));
        g.setPaint(sky);
        g.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
    }

    private static void drawGround(Graphics2D g) {
        GradientPaint ground = new GradientPaint(
                0, GameConfig.WINDOW_HEIGHT * 0.3f, new Color(70, 95, 55),
                0, GameConfig.WINDOW_HEIGHT, new Color(45, 58, 38));
        g.setPaint(ground);
        g.fillRect(0, (int) (GameConfig.WINDOW_HEIGHT * 0.28), GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
    }

    private static void drawBaseZones(Graphics2D g) {
        drawBasePlatform(g, 120, MapLayout.LANE_CENTER_Y, 140, new Color(55, 95, 145, 90), new Color(35, 65, 110, 120));
        drawBasePlatform(g, 1080, MapLayout.LANE_CENTER_Y, 140, new Color(145, 55, 55, 90), new Color(110, 35, 35, 120));
    }

    private static void drawBasePlatform(Graphics2D g, double wx, double wy, double size,
                                         Color top, Color side) {
        drawIsoTile(g, wx, wy, size, size * 0.55, top, side, 6);
    }

    private static void drawLane(Graphics2D g) {
        double[] laneRows = {MapLayout.LANE_CENTER_Y - 45, MapLayout.LANE_CENTER_Y - 15,
                MapLayout.LANE_CENTER_Y + 15, MapLayout.LANE_CENTER_Y + 45};
        for (double row : laneRows) {
            for (double wx = 180; wx <= 1020; wx += 36) {
                boolean alt = ((int) (wx / 36) % 2) == 0;
                Color top = alt ? new Color(115, 98, 72) : new Color(105, 88, 64);
                Color side = alt ? new Color(75, 62, 45) : new Color(65, 52, 38);
                drawIsoTile(g, wx, row, 34, 18, top, side, 4);
            }
        }
    }

    private static void drawLaneEdges(Graphics2D g) {
        g.setColor(new Color(255, 255, 255, 35));
        drawLaneLine(g, MapLayout.WORLD_MIN_Y + 8);
        drawLaneLine(g, MapLayout.WORLD_MAX_Y - 8);
    }

    private static void drawLaneLine(Graphics2D g, double worldY) {
        Point2D start = IsometricMath.worldToScreen(MapLayout.WORLD_MIN_X, worldY);
        Point2D end = IsometricMath.worldToScreen(MapLayout.WORLD_MAX_X, worldY);
        g.drawLine((int) start.getX(), (int) start.getY(), (int) end.getX(), (int) end.getY());
    }

    /**
     * 绘制带厚度的等距菱形地块（顶面 + 侧面），营造 3D 立体感。
     */
    public static void drawIsoTile(Graphics2D g, double worldX, double worldY,
                                   double halfW, double halfH,
                                   Color topColor, Color sideColor, int extrude) {
        Point2D c = IsometricMath.worldToScreen(worldX, worldY);
        double cx = c.getX();
        double cy = c.getY();

        int[] topX = {(int) cx, (int) (cx + halfW), (int) cx, (int) (cx - halfW)};
        int[] topY = {(int) (cy - halfH), (int) cy, (int) (cy + halfH), (int) cy};

        if (extrude > 0) {
            int[] rightX = {topX[1], topX[1], topX[1], topX[2]};
            int[] rightY = {topY[1], topY[1] + extrude, topY[2] + extrude, topY[2]};
            g.setColor(sideColor.darker());
            g.fillPolygon(new Polygon(rightX, rightY, 4));

            int[] leftX = {topX[3], topX[3], topX[2], topX[2]};
            int[] leftY = {topY[3], topY[3] + extrude, topY[2] + extrude, topY[2]};
            g.setColor(sideColor);
            g.fillPolygon(new Polygon(leftX, leftY, 4));
        }

        g.setColor(topColor);
        g.fillPolygon(new Polygon(topX, topY, 4));
        g.setColor(topColor.darker());
        g.drawPolygon(new Polygon(topX, topY, 4));
    }
}
