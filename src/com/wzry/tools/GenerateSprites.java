package com.wzry.tools;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One-off utility to generate placeholder sprites into src/sprites/. */
public class GenerateSprites {
    public static void main(String[] args) throws IOException {
        Path dir = Path.of("src", "sprites");
        Files.createDirectories(dir);
        write(dir, "hero_blue", 48, new Color(50, 120, 255), true);
        write(dir, "hero_red", 48, new Color(220, 60, 60), true);
        write(dir, "minion_blue", 32, new Color(80, 160, 255), true);
        write(dir, "minion_red", 32, new Color(255, 100, 100), true);
        write(dir, "tower_outer_blue", 64, new Color(40, 90, 200), false);
        write(dir, "tower_outer_red", 64, new Color(200, 50, 50), false);
        write(dir, "tower_inner_blue", 64, new Color(30, 70, 180), false);
        write(dir, "tower_inner_red", 64, new Color(180, 40, 40), false);
        write(dir, "crystal_blue", 56, new Color(0, 180, 255), false);
        write(dir, "crystal_red", 56, new Color(255, 80, 80), false);
        System.out.println("Sprites written to " + dir.toAbsolutePath());
    }

    private static void write(Path dir, String name, int size, Color color, boolean circle) throws IOException {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(color);
        int m = 4;
        if (circle) {
            g.fillOval(m, m, size - 2 * m, size - 2 * m);
        } else {
            g.fillRect(m, m, size - 2 * m, size - 2 * m);
        }
        g.dispose();
        ImageIO.write(img, "png", dir.resolve(name + ".png").toFile());
    }
}
