package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.Animal;
import com.floatingisland.model.Crop;
import com.floatingisland.model.Inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Set;

public class ShopPanel extends JPanel {
    private GameEngine gameEngine;
    private JPanel seedsSection;
    private JPanel animalsSection;
    private JPanel sellSection;

    public ShopPanel(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(240, 255, 255));

        JLabel titleLabel = new JLabel("🏪 商店系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        infoPanel.setOpaque(false);
        
        if (gameEngine.getPlayer() != null) {
            JLabel goldLabel = new JLabel("💰 当前金币: " + gameEngine.getPlayer().getGold());
            goldLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
            goldLabel.setForeground(new Color(255, 140, 0));
            infoPanel.add(goldLabel);
        }
        
        add(infoPanel, BorderLayout.SOUTH);

        JPanel mainContent = new JPanel();
        mainContent.setLayout(new BoxLayout(mainContent, BoxLayout.Y_AXIS));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(10, 10, 10, 10));

        seedsSection = createShopSection("🌱 种子商店");
        animalsSection = createShopSection("🐾 动物商店");
        sellSection = createShopSection("💰 出售物品");

        mainContent.add(seedsSection);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContent.add(animalsSection);
        mainContent.add(Box.createRigidArea(new Dimension(0, 20)));
        mainContent.add(sellSection);

        JScrollPane scrollPane = new JScrollPane(mainContent);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    private JPanel createShopSection(String title) {
        JPanel section = new JPanel(new BorderLayout());
        section.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBorder(new EmptyBorder(10, 10, 10, 10));
        section.add(titleLabel, BorderLayout.NORTH);
        
        JPanel contentPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEtchedBorder(),
            new EmptyBorder(10, 10, 10, 10)
        ));
        section.add(contentPanel, BorderLayout.CENTER);
        
        return section;
    }

    public void refresh() {
        refreshSeedsSection();
        refreshAnimalsSection();
        refreshSellSection();
        
        revalidate();
        repaint();
    }

    private void refreshSeedsSection() {
        JPanel content = (JPanel) ((BorderLayout) seedsSection.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        content.removeAll();
        
        for (Crop.CropType type : Crop.CropType.values()) {
            JPanel seedCard = createSeedCard(type);
            content.add(seedCard);
        }
        
        content.revalidate();
        content.repaint();
    }

    private void refreshAnimalsSection() {
        JPanel content = (JPanel) ((BorderLayout) animalsSection.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        content.removeAll();
        
        for (Animal.AnimalType type : Animal.AnimalType.values()) {
            JPanel animalCard = createAnimalCard(type);
            content.add(animalCard);
        }
        
        content.revalidate();
        content.repaint();
    }

    private void refreshSellSection() {
        JPanel content = (JPanel) ((BorderLayout) sellSection.getLayout()).getLayoutComponent(BorderLayout.CENTER);
        content.removeAll();
        
        if (gameEngine.getPlayer() == null) {
            JLabel emptyLabel = new JLabel("暂无可出售物品");
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 14));
            emptyLabel.setForeground(Color.GRAY);
            content.add(emptyLabel);
            content.revalidate();
            content.repaint();
            return;
        }
        
        Inventory inventory = gameEngine.getPlayer().getInventory();
        Set<String> itemNames = inventory.getItemNames();
        
        boolean hasSellableItems = false;
        for (String itemName : itemNames) {
            int sellPrice = getSellPrice(itemName);
            if (sellPrice > 0) {
                hasSellableItems = true;
                JPanel sellCard = createSellCard(itemName, inventory.getItemCount(itemName), sellPrice);
                content.add(sellCard);
            }
        }
        
        if (!hasSellableItems) {
            JLabel emptyLabel = new JLabel("暂无可出售物品");
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 14));
            emptyLabel.setForeground(Color.GRAY);
            content.add(emptyLabel);
        }
        
        content.revalidate();
        content.repaint();
    }

    private JPanel createSeedCard(Crop.CropType type) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(144, 238, 144), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(180, 200));

        JLabel iconLabel = new JLabel("🌱", JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(type.getDisplayName() + "种子", JLabel.CENTER);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + type.getDescription() + "</div></html>", JLabel.CENTER);
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setPreferredSize(new Dimension(160, 40));
        
        JLabel growthLabel = new JLabel("生长: " + type.getStages() + "阶段", JLabel.CENTER);
        growthLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        growthLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel sellLabel = new JLabel("收获价: " + type.getSellPrice() + " 金", JLabel.CENTER);
        sellLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        sellLabel.setForeground(new Color(34, 139, 34));
        sellLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("售价: " + type.getSeedPrice() + " 金", JLabel.CENTER);
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        priceLabel.setForeground(new Color(255, 140, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton buyBtn = new JButton("🛒 购买 x1");
        buyBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buyBtn.setMaximumSize(new Dimension(160, 30));
        buyBtn.addActionListener(e -> {
            int totalCost = type.getSeedPrice() * 1;
            int playerGold = gameEngine.getPlayer() != null ? gameEngine.getPlayer().getGold() : 0;
            
            if (gameEngine.buySeed(type, 1)) {
                JOptionPane.showMessageDialog(this, "购买成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
                refresh();
            } else {
                String errorMsg;
                if (playerGold < totalCost) {
                    errorMsg = "金币不足! 需要 " + totalCost + " 金币。";
                } else {
                    errorMsg = "背包已满! 请先清理背包空间。";
                }
                JOptionPane.showMessageDialog(this, errorMsg, "购买失败", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        JButton buy5Btn = new JButton("🛒 购买 x5");
        buy5Btn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        buy5Btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buy5Btn.setMaximumSize(new Dimension(160, 25));
        buy5Btn.addActionListener(e -> {
            int totalCost = type.getSeedPrice() * 5;
            int playerGold = gameEngine.getPlayer() != null ? gameEngine.getPlayer().getGold() : 0;
            
            if (gameEngine.buySeed(type, 5)) {
                JOptionPane.showMessageDialog(this, "购买成功!", "提示", JOptionPane.INFORMATION_MESSAGE);
                refresh();
            } else {
                String errorMsg;
                if (playerGold < totalCost) {
                    errorMsg = "金币不足! 需要 " + totalCost + " 金币。";
                } else {
                    errorMsg = "背包已满! 请先清理背包空间。";
                }
                JOptionPane.showMessageDialog(this, errorMsg, "购买失败", JOptionPane.WARNING_MESSAGE);
            }
        });

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(nameLabel);
        card.add(descLabel);
        card.add(growthLabel);
        card.add(sellLabel);
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(buyBtn);
        card.add(Box.createVerticalStrut(3));
        card.add(buy5Btn);

        return card;
    }

    private JPanel createAnimalCard(Animal.AnimalType type) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(176, 224, 230), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(180, 200));

        String emoji = getAnimalEmoji(type);
        JLabel iconLabel = new JLabel(emoji, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(type.getDisplayName(), JLabel.CENTER);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel descLabel = new JLabel("<html><div style='text-align: center;'>" + type.getDescription() + "</div></html>", JLabel.CENTER);
        descLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        descLabel.setForeground(Color.GRAY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descLabel.setPreferredSize(new Dimension(160, 40));
        
        JLabel productLabel = new JLabel("产出: " + type.getProductName(), JLabel.CENTER);
        productLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        productLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel valueLabel = new JLabel("产品价值: " + type.getBaseProductValue() + " 金", JLabel.CENTER);
        valueLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        valueLabel.setForeground(new Color(34, 139, 34));
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("售价: " + type.getPurchasePrice() + " 金", JLabel.CENTER);
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        priceLabel.setForeground(new Color(255, 140, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton buyBtn = new JButton("🛒 购买");
        buyBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buyBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        buyBtn.setMaximumSize(new Dimension(160, 30));
        buyBtn.addActionListener(e -> {
            if (gameEngine.buyAnimal(type)) {
                JOptionPane.showMessageDialog(this, "购买成功! 已添加到牧场。", "提示", JOptionPane.INFORMATION_MESSAGE);
                refresh();
            } else {
                JOptionPane.showMessageDialog(this, "购买失败! 可能是金币不足或没有空槽位。", "错误", JOptionPane.WARNING_MESSAGE);
            }
        });

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(nameLabel);
        card.add(descLabel);
        card.add(productLabel);
        card.add(valueLabel);
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(buyBtn);

        return card;
    }

    private JPanel createSellCard(String itemName, int quantity, int sellPrice) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(255, 215, 0), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(160, 150));

        String emoji = getItemEmoji(itemName);
        JLabel iconLabel = new JLabel(emoji, JLabel.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel nameLabel = new JLabel(itemName, JLabel.CENTER);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 13));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel qtyLabel = new JLabel("库存: " + quantity, JLabel.CENTER);
        qtyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        qtyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("售价: " + sellPrice + " 金/个", JLabel.CENTER);
        priceLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        priceLabel.setForeground(new Color(255, 140, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JButton sellBtn = new JButton("💰 出售 x1");
        sellBtn.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        sellBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        sellBtn.setMaximumSize(new Dimension(140, 25));
        sellBtn.addActionListener(e -> {
            if (gameEngine.sellItem(itemName, 1)) {
                JOptionPane.showMessageDialog(this, "成功出售 1 个 " + itemName, "提示", JOptionPane.INFORMATION_MESSAGE);
                refresh();
            }
        });
        
        if (quantity >= 5) {
            JButton sell5Btn = new JButton("💰 出售 x5");
            sell5Btn.setFont(new Font("微软雅黑", Font.PLAIN, 10));
            sell5Btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            sell5Btn.setMaximumSize(new Dimension(140, 22));
            sell5Btn.addActionListener(e -> {
                if (gameEngine.sellItem(itemName, 5)) {
                    JOptionPane.showMessageDialog(this, "成功出售 5 个 " + itemName, "提示", JOptionPane.INFORMATION_MESSAGE);
                    refresh();
                }
            });
            card.add(sell5Btn);
        }

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(3));
        card.add(nameLabel);
        card.add(qtyLabel);
        card.add(priceLabel);
        card.add(Box.createVerticalStrut(5));
        card.add(sellBtn);

        return card;
    }

    private String getAnimalEmoji(Animal.AnimalType type) {
        switch (type) {
            case CLOUDSHEEP: return "🐑";
            case STARCOW: return "🐄";
            case RAINBOWCHICKEN: return "🐔";
            case GOLDENBEE: return "🐝";
            default: return "🐾";
        }
    }

    private String getItemEmoji(String itemName) {
        if (itemName.contains("星星果")) return "⭐";
        if (itemName.contains("月光花")) return "🌸";
        if (itemName.contains("水晶蘑菇")) return "🍄";
        if (itemName.contains("云莓")) return "🫐";
        if (itemName.contains("彩虹玉米")) return "🌽";
        if (itemName.contains("云朵棉花")) return "☁️";
        if (itemName.contains("星空牛奶")) return "🥛";
        if (itemName.contains("彩虹蛋")) return "🥚";
        if (itemName.contains("金色蜂蜜")) return "🍯";
        return "📦";
    }

    private int getSellPrice(String itemName) {
        for (Crop.CropType type : Crop.CropType.values()) {
            if (type.getDisplayName().equals(itemName)) {
                return type.getSellPrice();
            }
        }
        for (Animal.AnimalType type : Animal.AnimalType.values()) {
            if (type.getProductName().equals(itemName)) {
                return type.getBaseProductValue();
            }
        }
        return 0;
    }
}
