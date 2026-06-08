package com.wzry.ui;

import com.wzry.config.GameConfig;
import com.wzry.hero.HeroRole;
import com.wzry.hero.HeroTemplate;
import com.wzry.render.SpriteLoader;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class HeroSelectPanel extends javax.swing.JPanel {
    private static final int H_MARGIN = 20;
    private static final int CARD_GAP = 10;
    private static final int CARD_PADDING = 6;
    /** 头像区域宽高比 3:4（宽:高） */
    private static final int PORTRAIT_RATIO_W = 3;
    private static final int PORTRAIT_RATIO_H = 4;
    private static final int CONFIRM_W = 160;
    private static final int CONFIRM_H = 44;

    private final Map<HeroTemplate, Rectangle> cardBounds = new EnumMap<>(HeroTemplate.class);
    private final Rectangle confirmBounds = new Rectangle();

    private HeroTemplate selected = HeroTemplate.CHANG_E;
    private final Consumer<HeroTemplate> onConfirm;

    public HeroSelectPanel(Consumer<HeroTemplate> onConfirm) {
        this.onConfirm = onConfirm;
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                HeroTemplate hit = hitCard(e.getX(), e.getY());
                if (hit != null) {
                    selected = hit;
                    repaint();
                    return;
                }
                if (confirmBounds.contains(e.getX(), e.getY())) {
                    onConfirm.accept(selected);
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (confirmBounds.contains(e.getX(), e.getY()) || hitCard(e.getX(), e.getY()) != null) {
                    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                } else {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        });
    }

    public HeroTemplate getSelected() {
        return selected;
    }

    private HeroTemplate hitCard(int x, int y) {
        for (Map.Entry<HeroTemplate, Rectangle> entry : cardBounds.entrySet()) {
            if (entry.getValue().contains(x, y)) {
                return entry.getKey();
            }
        }
        return null;
    }

    private int cardWidth() {
        HeroTemplate[] heroes = HeroTemplate.values();
        int totalGap = CARD_GAP * (heroes.length - 1);
        return (getWidth() - H_MARGIN * 2 - totalGap) / heroes.length;
    }

    private int portraitWidth(int cardW) {
        return cardW - CARD_PADDING * 2;
    }

    private int portraitHeight(int portraitW) {
        return portraitW * PORTRAIT_RATIO_H / PORTRAIT_RATIO_W;
    }

    private int cardHeight(int cardW) {
        int portraitH = portraitHeight(portraitWidth(cardW));
        return CARD_PADDING + portraitH + 108;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        GradientPaint bg = new GradientPaint(0, 0, new Color(25, 35, 55), 0, getHeight(), new Color(15, 20, 30));
        g2.setPaint(bg);
        g2.fillRect(0, 0, getWidth(), getHeight());

        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 32));
        g2.setColor(new Color(230, 235, 255));
        String title = "选择你的英雄";
        int tw = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (getWidth() - tw) / 2, 50);

        cardBounds.clear();
        int cardW = cardWidth();
        int cardH = cardHeight(cardW);
        int rowY = 72;
        int x = H_MARGIN;

        for (HeroTemplate hero : HeroTemplate.values()) {
            drawHeroCard(g2, hero, x, rowY, cardW, cardH);
            cardBounds.put(hero, new Rectangle(x, rowY, cardW, cardH));
            x += cardW + CARD_GAP;
        }

        drawDetailPanel(g2);
        drawConfirmButton(g2);
    }

    private void drawHeroCard(Graphics2D g2, HeroTemplate hero, int x, int y, int cardW, int cardH) {
        boolean picked = hero == selected;

        g2.setColor(picked ? new Color(50, 70, 110, 230) : new Color(30, 38, 55, 210));
        g2.fillRoundRect(x, y, cardW, cardH, 12, 12);
        g2.setColor(picked ? new Color(255, 210, 80) : roleColor(hero.getRole()).darker());
        g2.drawRoundRect(x, y, cardW, cardH, 12, 12);

        int portraitW = portraitWidth(cardW);
        int portraitH = portraitHeight(portraitW);
        int portraitX = x + CARD_PADDING;
        int portraitY = y + CARD_PADDING;
        drawPortrait(g2, hero, portraitX, portraitY, portraitW, portraitH);

        int textX = x + CARD_PADDING;
        int nameY = portraitY + portraitH + 22;
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        g2.drawString(hero.getDisplayName(), textX, nameY);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 11));
        g2.setColor(roleColor(hero.getRole()));
        g2.drawString(hero.getRole().getLabel() + " · " + hero.getDamageType().getLabel(), textX, nameY + 18);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 10));
        int lineY = nameY + 36;
        drawStatLine(g2, textX, lineY, "生命", (int) hero.getMaxHp());
        drawStatLine(g2, textX, lineY + 15, "防御", (int) hero.getDefense());
        drawStatLine(g2, textX, lineY + 30, "普攻", (int) hero.getBasicDamage());
        drawStatLine(g2, textX, lineY + 45, "技能", (int) hero.getSkillDamage());
    }

    private void drawPortrait(Graphics2D g2, HeroTemplate hero, int x, int y, int boxW, int boxH) {
        g2.setColor(new Color(15, 20, 35));
        g2.fillRoundRect(x, y, boxW, boxH, 8, 8);

        BufferedImage img = SpriteLoader.get(hero.getPortraitSpriteKey());
        if (img != null) {
            double scale = Math.min((double) boxW / img.getWidth(), (double) boxH / img.getHeight());
            int drawW = (int) (img.getWidth() * scale);
            int drawH = (int) (img.getHeight() * scale);
            int drawX = x + (boxW - drawW) / 2;
            int drawY = y + (boxH - drawH) / 2;

            g2.setClip(x, y, boxW, boxH);
            g2.drawImage(img, drawX, drawY, drawW, drawH, null);
            g2.setClip(null);
        }

        g2.setColor(new Color(80, 90, 120));
        g2.drawRoundRect(x, y, boxW, boxH, 8, 8);
    }

    private void drawStatLine(Graphics2D g2, int x, int y, String label, int value) {
        g2.setColor(new Color(160, 170, 190));
        g2.drawString(label + ":", x, y);
        g2.setColor(new Color(240, 245, 255));
        g2.drawString(String.valueOf(value), x + 32, y);
    }

    private void drawDetailPanel(Graphics2D g2) {
        int px = H_MARGIN;
        int py = getHeight() - 118;
        int pw = getWidth() - H_MARGIN * 2 - CONFIRM_W - 24;
        int ph = 88;

        g2.setColor(new Color(20, 26, 40, 220));
        g2.fillRoundRect(px, py, pw, ph, 12, 12);
        g2.setColor(new Color(90, 110, 150));
        g2.drawRoundRect(px, py, pw, ph, 12, 12);

        int detailPortraitW = 48;
        int detailPortraitH = detailPortraitW * PORTRAIT_RATIO_H / PORTRAIT_RATIO_W;
        int detailPortraitY = py + (ph - detailPortraitH) / 2;
        drawPortrait(g2, selected, px + 12, detailPortraitY, detailPortraitW, detailPortraitH);

        int textX = px + 12 + detailPortraitW + 16;
        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 16));
        g2.setColor(new Color(255, 215, 100));
        g2.drawString("已选：" + selected.getDisplayName()
                + "  [" + selected.getRole().getLabel() + " · "
                + selected.getDamageType().getLabel() + "]", textX, py + 28);

        g2.setFont(new Font("Microsoft YaHei", Font.PLAIN, 13));
        g2.setColor(Color.WHITE);
        String detail = String.format(
                "生命 %.0f  |  防御 %.0f  |  普攻 %.0f  |  技能 %.0f",
                selected.getMaxHp(), selected.getDefense(),
                selected.getBasicDamage(), selected.getSkillDamage());
        g2.drawString(detail, textX, py + 52);
        g2.setColor(new Color(170, 180, 200));
        g2.drawString(roleDescription(selected), textX, py + 72);
    }

    private void drawConfirmButton(Graphics2D g2) {
        int x = getWidth() - CONFIRM_W - H_MARGIN;
        int y = getHeight() - 106;
        confirmBounds.setBounds(x, y, CONFIRM_W, CONFIRM_H);

        g2.setColor(new Color(60, 130, 220));
        g2.fillRoundRect(x, y, CONFIRM_W, CONFIRM_H, 10, 10);
        g2.setColor(new Color(120, 180, 255));
        g2.drawRoundRect(x, y, CONFIRM_W, CONFIRM_H, 10, 10);

        g2.setFont(new Font("Microsoft YaHei", Font.BOLD, 18));
        g2.setColor(Color.WHITE);
        String text = "开始游戏";
        int tw = g2.getFontMetrics().stringWidth(text);
        g2.drawString(text, x + (CONFIRM_W - tw) / 2, y + 29);
    }

    private static Color roleColor(HeroRole role) {
        return switch (role) {
            case MAGE -> new Color(130, 110, 255);
            case MARKSMAN -> new Color(255, 170, 70);
            case WARRIOR -> new Color(220, 80, 80);
        };
    }

    private static String roleDescription(HeroTemplate hero) {
        return switch (hero.getRole()) {
            case MAGE -> "法师：技能伤害高、普攻较低，生命与防御适中。";
            case MARKSMAN -> "射手：普攻伤害高、技能适中，生命与防御较低。";
            case WARRIOR -> "战士：普攻与技能适中，生命与防御较高。";
        };
    }
}
