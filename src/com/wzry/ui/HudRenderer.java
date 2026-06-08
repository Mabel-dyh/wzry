package com.wzry.ui;

import com.wzry.GamePhase;
import com.wzry.config.GameConfig;
import com.wzry.entity.Hero;
import com.wzry.render.IsometricMath;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public final class HudRenderer {
    private HudRenderer() {}

    public static void drawPlayingHud(Graphics2D g, Hero player) {
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));

        if (player.isWaitingRespawn()) {
            g.setColor(new Color(255, 180, 80));
            g.drawString(String.format("复活中: %.1fs", player.getRespawnSecondsRemaining()), 16, 24);
            g.setColor(Color.WHITE);
            g.drawString("等待复活...", 16, 48);
            return;
        }

        g.setColor(Color.WHITE);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 15));
        g.drawString(player.getDisplayName() + " [" + player.getTemplate().getRole().getLabel()
                + "·" + player.getDamageType().getLabel() + "]", 16, 20);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 16));
        if (player.getSkillCooldownMs() > 0) {
            g.drawString(String.format("技能(K): %.1fs", player.getSkillCooldownMs() / 1000.0), 16, 44);
        } else {
            g.setColor(new Color(120, 255, 120));
            g.drawString(String.format("技能(K): 就绪 [范围%.0f]", player.getSkillAttackRange()), 16, 44);
        }

        g.setColor(Color.WHITE);
        g.drawString(String.format("普攻(J) %.0f | 物防%.0f 法防%.0f | 回城(B)",
                player.getEffectiveBasicDamage(), player.getPhysicalDefense(), player.getMagicDefense()), 16, 68);
        g.drawString(String.format("技能 %.0f | 生命 %.0f/%.0f",
                player.getEffectiveSkillDamage(), player.getHp(), player.getMaxHp()), 16, 92);

        if (player.isRecalling()) {
            int barW = 50;
            var foot = IsometricMath.footPosition(player);
            int x = (int) foot.getX() - barW / 2;
            int y = (int) foot.getY() + 10;
            g.setColor(new Color(255, 255, 255, 180));
            g.fillRect(x, y, barW, 6);
            g.setColor(new Color(100, 200, 255));
            g.fillRect(x, y, (int) (barW * player.getRecallProgress()), 6);
            g.setColor(Color.BLACK);
            g.drawRect(x, y, barW, 6);
        }
    }

    public static void drawGameOver(Graphics2D g, boolean playerWon) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);

        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 48));
        g.setColor(playerWon ? new Color(100, 255, 150) : new Color(255, 100, 100));
        String title = playerWon ? "胜利！" : "失败！";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (GameConfig.WINDOW_WIDTH - tw) / 2, GameConfig.WINDOW_HEIGHT / 2 - 20);

        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 22));
        g.setColor(Color.WHITE);
        String hint = "按 R 键返回选英雄";
        int hw = g.getFontMetrics().stringWidth(hint);
        g.drawString(hint, (GameConfig.WINDOW_WIDTH - hw) / 2, GameConfig.WINDOW_HEIGHT / 2 + 30);
    }

    public static void drawControlsHint(Graphics2D g) {
        g.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g.setColor(new Color(200, 200, 200));
        g.drawString("A/D沿路  W/S横移  右上装备库点击购买", GameConfig.WINDOW_WIDTH - 280, GameConfig.WINDOW_HEIGHT - 12);
    }

    public static void drawRespawnMarkers(Graphics2D g, Hero player, Hero enemy) {
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, 14));
        drawHeroRespawnMarker(g, player);
        drawHeroRespawnMarker(g, enemy);
    }

    private static void drawHeroRespawnMarker(Graphics2D g, Hero hero) {
        if (!hero.isWaitingRespawn()) {
            return;
        }
        var foot = IsometricMath.worldToScreen(hero.getSpawnX(), hero.getSpawnY());
        String text = String.format("复活 %.1fs", hero.getRespawnSecondsRemaining());
        int tw = g.getFontMetrics().stringWidth(text);
        int x = (int) foot.getX() - tw / 2;
        int y = (int) foot.getY() - 40;
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRoundRect(x - 4, y - 16, tw + 8, 22, 8, 8);
        g.setColor(hero.getTeam() == com.wzry.entity.Team.BLUE ? new Color(120, 180, 255) : new Color(255, 120, 120));
        g.drawString(text, x, y);
    }
}
