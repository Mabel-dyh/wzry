package com.wzry;

import com.wzry.config.GameConfig;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

public class GameLoop implements Runnable {
    private volatile boolean running = true;
    private final Game game;
    private final GamePanel gamePanel;
    private final JComponent repaintTarget;

    public GameLoop(Game game, GamePanel gamePanel, JComponent repaintTarget) {
        this.game = game;
        this.gamePanel = gamePanel;
        this.repaintTarget = repaintTarget;
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            long deltaMs = Math.max(1, (now - lastTime) / 1_000_000);
            lastTime = now;

            game.update(deltaMs, gamePanel.getInputState());

            SwingUtilities.invokeLater(repaintTarget::repaint);

            long frameTime = System.nanoTime() - now;
            long sleepMs = GameConfig.FRAME_MS - frameTime / 1_000_000;
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void stop() {
        running = false;
    }
}
