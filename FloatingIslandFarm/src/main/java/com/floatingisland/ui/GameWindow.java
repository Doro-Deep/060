package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.*;
import com.floatingisland.util.SaveManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class GameWindow extends JFrame implements GameEngine.GameListener {
    private GameEngine gameEngine;
    private JPanel mainPanel;
    private CardLayout cardLayout;
    private JLabel goldLabel;
    private JLabel levelLabel;
    private JLabel expLabel;
    private JLabel timeLabel;
    private FarmPanel farmPanel;
    private AnimalPanel animalPanel;
    private OrderPanel orderPanel;
    private InventoryPanel inventoryPanel;
    private ShopPanel shopPanel;
    private boolean gamePanelCreated = false;

    public GameWindow() {
        setTitle("漂浮岛农场物语");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
            } catch (Exception ex) {
            }
        }
        
        gameEngine = new GameEngine();
        gameEngine.addGameListener(this);
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });
        
        initUI();
        showStartScreen();
    }

    private void initUI() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        mainPanel.add(createStartPanel(), "start");
        mainPanel.add(createPlaceholderPanel(), "game");
        mainPanel.add(createSaveLoadPanel(), "saveload");
        
        add(mainPanel);
    }

    private JPanel createPlaceholderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(240, 255, 240));
        
        JLabel label = new JLabel("游戏加载中...", JLabel.CENTER);
        label.setFont(new Font("微软雅黑", Font.BOLD, 24));
        panel.add(label, BorderLayout.CENTER);
        
        return panel;
    }

    private void ensureGamePanelCreated() {
        if (!gamePanelCreated && gameEngine.getPlayer() != null && gameEngine.getIsland() != null) {
            mainPanel.remove(1);
            mainPanel.add(createGamePanel(), "game");
            gamePanelCreated = true;
            updateStatusBar();
            updateAllPanels();
        }
    }

    private JPanel createStartPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(135, 206, 235));
        
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("🏝️ 漂浮岛农场物语 🌾");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        panel.add(titlePanel, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        JButton newGameBtn = createStyledButton("🎮 开始新游戏");
        newGameBtn.addActionListener(e -> showNewGameDialog());
        buttonPanel.add(newGameBtn, gbc);
        
        JButton loadGameBtn = createStyledButton("📁 读取存档");
        loadGameBtn.addActionListener(e -> showSaveLoadScreen());
        buttonPanel.add(loadGameBtn, gbc);
        
        JButton exitBtn = createStyledButton("🚪 退出游戏");
        exitBtn.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitBtn, gbc);
        
        JPanel southPanel = new JPanel(new FlowLayout());
        southPanel.setOpaque(false);
        southPanel.setBorder(new EmptyBorder(50, 0, 100, 0));
        southPanel.add(buttonPanel);
        panel.add(southPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        JPanel statusBar = createStatusBar();
        panel.add(statusBar, BorderLayout.NORTH);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        farmPanel = new FarmPanel(gameEngine);
        JScrollPane farmScroll = new JScrollPane(farmPanel);
        farmScroll.getVerticalScrollBar().setUnitIncrement(16);
        tabbedPane.addTab("🌾 农田", farmScroll);
        
        animalPanel = new AnimalPanel(gameEngine);
        JScrollPane animalScroll = new JScrollPane(animalPanel);
        animalScroll.getVerticalScrollBar().setUnitIncrement(16);
        tabbedPane.addTab("🐑 牧场", animalScroll);
        
        orderPanel = new OrderPanel(gameEngine);
        JScrollPane orderScroll = new JScrollPane(orderPanel);
        orderScroll.getVerticalScrollBar().setUnitIncrement(16);
        tabbedPane.addTab("📋 订单", orderScroll);
        
        inventoryPanel = new InventoryPanel(gameEngine);
        JScrollPane invScroll = new JScrollPane(inventoryPanel);
        invScroll.getVerticalScrollBar().setUnitIncrement(16);
        tabbedPane.addTab("🎒 背包", invScroll);
        
        shopPanel = new ShopPanel(gameEngine);
        JScrollPane shopScroll = new JScrollPane(shopPanel);
        shopScroll.getVerticalScrollBar().setUnitIncrement(16);
        tabbedPane.addTab("🏪 商店", shopScroll);
        
        panel.add(tabbedPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("💾 保存");
        saveBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        saveBtn.addActionListener(e -> saveGame());
        buttonPanel.add(saveBtn);
        
        JButton upgradeBtn = new JButton("🏗️ 升级岛屿");
        upgradeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        upgradeBtn.addActionListener(e -> upgradeIsland());
        buttonPanel.add(upgradeBtn);
        
        JButton backBtn = new JButton("🏠 返回菜单");
        backBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        backBtn.addActionListener(e -> showStartScreen());
        buttonPanel.add(backBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.setBackground(new Color(255, 248, 220));
        
        goldLabel = new JLabel("💰 金币: 0");
        goldLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        levelLabel = new JLabel("⭐ 等级: 1");
        levelLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        expLabel = new JLabel("📊 经验: 0/100");
        expLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        timeLabel = new JLabel("⏱️ 游戏时间: 00:00:00");
        timeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        
        statusBar.add(goldLabel);
        statusBar.add(levelLabel);
        statusBar.add(expLabel);
        statusBar.add(timeLabel);
        
        return statusBar;
    }

    private JPanel createSaveLoadPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("📁 存档管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JPanel savesPanel = new JPanel(new GridBagLayout());
        savesPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "可用存档",
            TitledBorder.CENTER, TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 14)
        ));
        
        refreshSavesPanel(savesPanel);
        
        JScrollPane scrollPane = new JScrollPane(savesPanel);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("🔄 刷新列表");
        refreshBtn.addActionListener(e -> {
            refreshSavesPanel(savesPanel);
            revalidate();
            repaint();
        });
        buttonPanel.add(refreshBtn);
        
        JButton backBtn = new JButton("⬅️ 返回");
        backBtn.addActionListener(e -> showStartScreen());
        buttonPanel.add(backBtn);
        
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }

    private void refreshSavesPanel(JPanel savesPanel) {
        savesPanel.removeAll();
        
        List<String> saves = SaveManager.listSaveFiles();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        
        if (saves.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无存档记录", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 16));
            savesPanel.add(emptyLabel, gbc);
        } else {
            for (String saveName : saves) {
                JPanel saveItemPanel = new JPanel(new BorderLayout());
                saveItemPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                    new EmptyBorder(10, 10, 10, 10)
                ));
                
                JLabel nameLabel = new JLabel("📄 " + saveName);
                nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
                saveItemPanel.add(nameLabel, BorderLayout.WEST);
                
                JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                JButton loadBtn = new JButton("📂 读取");
                loadBtn.addActionListener(e -> loadSave(saveName));
                JButton deleteBtn = new JButton("🗑️ 删除");
                deleteBtn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(this,
                        "确定要删除存档: " + saveName + "?",
                        "确认删除",
                        JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        SaveManager.deleteSave(saveName);
                        refreshSavesPanel(savesPanel);
                        revalidate();
                        repaint();
                    }
                });
                btnPanel.add(loadBtn);
                btnPanel.add(deleteBtn);
                saveItemPanel.add(btnPanel, BorderLayout.EAST);
                
                savesPanel.add(saveItemPanel, gbc);
            }
        }
        
        savesPanel.revalidate();
        savesPanel.repaint();
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 18));
        button.setPreferredSize(new Dimension(200, 50));
        button.setBackground(new Color(255, 215, 0));
        button.setForeground(Color.BLACK);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        return button;
    }

    private void showNewGameDialog() {
        String playerName = JOptionPane.showInputDialog(this,
            "请输入你的名字:",
            "创建新游戏",
            JOptionPane.QUESTION_MESSAGE);
        
        if (playerName != null && !playerName.trim().isEmpty()) {
            try {
                gameEngine.newGame(playerName.trim());
                gamePanelCreated = false;
                ensureGamePanelCreated();
                gameEngine.startGameLoop();
                cardLayout.show(mainPanel, "game");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "创建游戏失败: " + e.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    private void showStartScreen() {
        if (gameEngine.isRunning()) {
            gameEngine.stopGameLoop();
        }
        cardLayout.show(mainPanel, "start");
    }

    private void showSaveLoadScreen() {
        refreshSavesPanel((JPanel)((JScrollPane)((JPanel)mainPanel.getComponent(2)).getComponent(1)).getViewport().getView());
        cardLayout.show(mainPanel, "saveload");
    }

    private void loadSave(String saveName) {
        try {
            if (gameEngine.loadGame(saveName)) {
                gamePanelCreated = false;
                ensureGamePanelCreated();
                gameEngine.startGameLoop();
                cardLayout.show(mainPanel, "game");
            } else {
                JOptionPane.showMessageDialog(this,
                    "无法读取存档: " + saveName,
                    "错误",
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "读取存档失败: " + e.getMessage(),
                "错误",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void saveGame() {
        if (gameEngine.saveGame()) {
            JOptionPane.showMessageDialog(this,
                "游戏已保存!",
                "保存成功",
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            String saveName = JOptionPane.showInputDialog(this,
                "请输入存档名称:",
                "保存游戏",
                JOptionPane.QUESTION_MESSAGE);
            if (saveName != null && !saveName.trim().isEmpty()) {
                if (gameEngine.saveGameAs(saveName.trim())) {
                    JOptionPane.showMessageDialog(this,
                        "游戏已保存!",
                        "保存成功",
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                        "保存失败!",
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void upgradeIsland() {
        if (gameEngine.getIsland() == null) return;
        
        int cost = gameEngine.getIsland().getUpgradeCost();
        int confirm = JOptionPane.showConfirmDialog(this,
            "升级岛屿需要 " + cost + " 金币，确定升级吗？",
            "升级岛屿",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (gameEngine.upgradeIsland()) {
                JOptionPane.showMessageDialog(this,
                    "岛屿升级成功! 新增了农田和牧场槽位。",
                    "升级成功",
                    JOptionPane.INFORMATION_MESSAGE);
                gamePanelCreated = false;
                ensureGamePanelCreated();
            } else {
                JOptionPane.showMessageDialog(this,
                    "金币不足!",
                    "升级失败",
                    JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleExit() {
        int choice = JOptionPane.showOptionDialog(this,
            "是否要在退出前保存游戏?",
            "退出确认",
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            new String[]{"保存并退出", "直接退出", "取消"},
            "保存并退出");
        
        if (choice == 0) {
            if (gameEngine.getPlayer() != null) {
                if (!gameEngine.saveGame() && gameEngine.getCurrentSaveName() == null) {
                    String saveName = JOptionPane.showInputDialog(this,
                        "请输入存档名称:",
                        "保存游戏",
                        JOptionPane.QUESTION_MESSAGE);
                    if (saveName != null && !saveName.trim().isEmpty()) {
                        gameEngine.saveGameAs(saveName.trim());
                    }
                }
            }
            if (gameEngine.isRunning()) {
                gameEngine.stopGameLoop();
            }
            System.exit(0);
        } else if (choice == 1) {
            if (gameEngine.isRunning()) {
                gameEngine.stopGameLoop();
            }
            System.exit(0);
        }
    }

    private void updateStatusBar() {
        if (gameEngine.getPlayer() == null || goldLabel == null) return;
        
        Player player = gameEngine.getPlayer();
        goldLabel.setText("💰 金币: " + player.getGold());
        levelLabel.setText("⭐ 等级: " + player.getLevel());
        expLabel.setText("📊 经验: " + player.getExperience() + "/" + player.getExperienceToNextLevel());
        
        long totalSeconds = gameEngine.getTotalPlayTime();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        timeLabel.setText(String.format("⏱️ 游戏时间: %02d:%02d:%02d", hours, minutes, seconds));
    }

    private void updateAllPanels() {
        if (farmPanel != null) farmPanel.refresh();
        if (animalPanel != null) animalPanel.refresh();
        if (orderPanel != null) orderPanel.refresh();
        if (inventoryPanel != null) inventoryPanel.refresh();
        if (shopPanel != null) shopPanel.refresh();
    }

    @Override
    public void onGameUpdate() {
        SwingUtilities.invokeLater(() -> {
            ensureGamePanelCreated();
            updateStatusBar();
            updateAllPanels();
        });
    }

    @Override
    public void onOrderCompleted(Order order) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "订单完成! 获得 " + order.getTotalReward() + " 金币和 " + 
                order.getReputationReward() + " 声望",
                "🎉 订单完成",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void onOrderExpired(Order order) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "来自 " + order.getCustomerName() + " 的订单已过期!",
                "⚠️ 订单过期",
                JOptionPane.WARNING_MESSAGE);
        });
    }

    @Override
    public void onCropHarvested(Crop crop) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "收获了 " + crop.getName() + "!",
                "🌾 收获成功",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void onAnimalProductCollected(Animal animal, String product) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "从 " + animal.getName() + " 收集了 " + product + "!",
                "🥚 收集成功",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void onLevelUp(int newLevel) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(this,
                "恭喜! 你升级到了 " + newLevel + " 级!",
                "⭐ 升级!",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
