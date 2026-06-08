package com.wzry;

import com.wzry.db.DatabaseManager;
import com.wzry.db.UserSession;
import com.wzry.ui.AuthPanel;
import com.wzry.ui.BattleHistoryPanel;
import com.wzry.ui.HeroSelectPanel;
import com.wzry.ui.MainMenuPanel;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Main {
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                DatabaseManager.initialize();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "数据库连接失败，请确认 MySQL 已启动，并检查 DatabaseConfig 中的账号密码。\n\n" + e.getMessage(),
                        "启动失败",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            Game game = new Game();
            GamePanel gamePanel = new GamePanel(game);

            CardLayout cards = new CardLayout();
            JPanel root = new JPanel(cards);

            MainMenuPanel menuPanel = new MainMenuPanel();
            BattleHistoryPanel historyPanel = new BattleHistoryPanel();
            HeroSelectPanel selectPanel = new HeroSelectPanel(template -> {
                game.startMatch(template);
                cards.show(root, "game");
                gamePanel.requestFocusInWindow();
            });

            AuthPanel authPanel = new AuthPanel(user -> {
                menuPanel.refreshWelcome();
                cards.show(root, "menu");
                menuPanel.requestFocusInWindow();
            });

            menuPanel.setOnStart(() -> {
                game.openHeroSelect();
                cards.show(root, "select");
                selectPanel.requestFocusInWindow();
            });
            menuPanel.setOnShowHistory(() -> {
                historyPanel.reload();
                cards.show(root, "history");
                historyPanel.requestFocusInWindow();
            });
            menuPanel.setOnLogout(() -> {
                UserSession.logout();
                authPanel.resetFields();
                cards.show(root, "auth");
                authPanel.requestFocusInWindow();
            });

            historyPanel.setOnBack(() -> {
                cards.show(root, "menu");
                menuPanel.requestFocusInWindow();
            });

            root.add(authPanel, "auth");
            root.add(menuPanel, "menu");
            root.add(historyPanel, "history");
            root.add(selectPanel, "select");
            root.add(gamePanel, "game");

            game.setOnReturnToMainMenu(() -> {
                menuPanel.showMenu();
                menuPanel.refreshWelcome();
                cards.show(root, "menu");
                menuPanel.requestFocusInWindow();
            });

            game.setOnReturnToHeroSelect(() -> cards.show(root, "select"));

            JFrame frame = new JFrame("王者荣耀 1v1 - 墨家机关道");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.add(root);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);

            GameLoop loop = new GameLoop(game, gamePanel, root);
            Thread gameThread = new Thread(loop, "GameLoop");
            gameThread.setDaemon(true);
            gameThread.start();

            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    loop.stop();
                }
            });

            frame.setVisible(true);
            cards.show(root, "auth");
            authPanel.requestFocusInWindow();
        });
    }
}
