package com.wzry.render;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public final class SpriteLoader {
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();

    private SpriteLoader() {}

    public static BufferedImage get(String key) {
        return CACHE.computeIfAbsent(key, SpriteLoader::loadOrFallback);
    }

    private static BufferedImage loadOrFallback(String key) {
        for (String ext : new String[]{".png", ".jpg", ".jpeg"}) {
            String path = "/sprites/" + key + ext;
            try (InputStream in = SpriteLoader.class.getResourceAsStream(path)) {
                if (in != null) {
                    return ImageIO.read(in);
                }
            } catch (IOException ignored) {
            }
        }
        return createFallback(key);
    }

    private static BufferedImage createFallback(String key) {
        int size = 48;
        Color color = Color.GRAY;
        if (key.contains("hero_blue")) {
            color = new Color(50, 120, 255);
        } else if (key.contains("hero_red")) {
            color = new Color(220, 60, 60);
        } else if (key.contains("minion_blue")) {
            color = new Color(80, 160, 255);
            size = 32;
        } else if (key.contains("minion_red")) {
            color = new Color(255, 100, 100);
            size = 32;
        } else if (key.contains("tower")) {
            color = key.contains("blue") ? new Color(40, 90, 200) : new Color(200, 50, 50);
            size = 64;
        } else if (key.contains("crystal")) {
            color = key.contains("blue") ? new Color(0, 180, 255) : new Color(255, 80, 80);
            size = 56;
        }

        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        if (key.contains("tower") || key.contains("crystal")) {
            g.fillRect(4, 4, size - 8, size - 8);
        } else {
            g.fillOval(2, 2, size - 4, size - 4);
        }
        g.dispose();
        return img;
    }
}
