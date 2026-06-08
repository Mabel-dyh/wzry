package com.wzry;

import com.wzry.config.GameConfig;
import com.wzry.entity.Entity;
import com.wzry.input.InputState;
import com.wzry.render.EntityRenderer;
import com.wzry.render.HealthBarRenderer;
import com.wzry.render.IsometricMath;
import com.wzry.render.MapRenderer;
import com.wzry.ui.HudRenderer;
import com.wzry.ui.SettlementRenderer;
import com.wzry.ui.ShopRenderer;
import com.wzry.ui.StatsBoxRenderer;
import com.wzry.ui.SurrenderButtonRenderer;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GamePanel extends JPanel {
    private final Game game;
    private final InputState inputState = new InputState();

    public GamePanel(Game game) {
        this.game = game;
        setPreferredSize(new Dimension(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT));
        setBackground(new Color(30, 45, 30));
        setFocusable(true);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                inputState.keyPressed(e.getKeyCode());
                handleActionKeys(e.getKeyCode(), true);
            }

            @Override
            public void keyReleased(KeyEvent e) {
                inputState.keyReleased(e.getKeyCode());
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                if (game.trySettlementHomeAt(e.getX(), e.getY())) {
                    repaint();
                    return;
                }
                if (game.trySurrenderAt(e.getX(), e.getY())) {
                    repaint();
                    return;
                }
                if (game.tryBuyEquipmentAt(e.getX(), e.getY())) {
                    repaint();
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean hover = ShopRenderer.hitTest(e.getX(), e.getY()) != null
                        || SurrenderButtonRenderer.hitTest(e.getX(), e.getY())
                        || (game.getPhase() == GamePhase.GAME_OVER
                        && SettlementRenderer.hitHomeButton(e.getX(), e.getY()));
                setCursor(hover ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    private void handleActionKeys(int keyCode, boolean pressed) {
        if (!pressed) {
            return;
        }
        if (keyCode == KeyEvent.VK_J) {
            inputState.triggerAttack();
        } else if (keyCode == KeyEvent.VK_K) {
            inputState.triggerSkill();
        } else if (keyCode == KeyEvent.VK_B) {
            inputState.triggerRecall();
        } else if (keyCode == KeyEvent.VK_R) {
            inputState.triggerRestart();
        }
    }

    public InputState getInputState() {
        return inputState;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        MapRenderer.draw(g2);

        synchronized (game) {
            if (game.getPhase() != GamePhase.PLAYING && game.getPhase() != GamePhase.GAME_OVER) {
                return;
            }

            List<Entity> sorted = new ArrayList<>();
            for (Entity entity : game.getEntities()) {
                if (entity.isAlive()) {
                    sorted.add(entity);
                }
            }
            sorted.sort(Comparator.comparingDouble(IsometricMath::depthKey));

            for (Entity entity : sorted) {
                EntityRenderer.draw(g2, entity);
                HealthBarRenderer.draw(g2, entity);
            }

            game.getAttackEffects().draw(g2);
            game.getGoldEffects().draw(g2);
            game.getDamageIndicator().draw(g2);
            HudRenderer.drawRespawnMarkers(g2, game.getPlayerHero(), game.getEnemyHero());
            HudRenderer.drawPlayingHud(g2, game.getPlayerHero());
            StatsBoxRenderer.draw(g2, game.getMatchStats().getKills(), game.getMatchStats().getDeaths());
            ShopRenderer.draw(g2, game.getPlayerEconomy().getGold(), game.getPlayerHero());
            HudRenderer.drawControlsHint(g2);

            if (game.getPhase() == GamePhase.PLAYING) {
                SurrenderButtonRenderer.draw(g2);
            }

            if (game.getPhase() == GamePhase.GAME_OVER) {
                SettlementRenderer.draw(g2, game.isPlayerWon(), game.isSurrendered(),
                        game.getMatchStats().getKills(), game.getMatchStats().getDeaths());
            }
        }
    }
}
