package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.Inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Set;

public class InventoryPanel extends JPanel {
    private GameEngine gameEngine;
    private JPanel itemsContainer;

    public InventoryPanel(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(255, 245, 238));

        JLabel titleLabel = new JLabel("🎒 背包系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 10));
        infoPanel.setOpaque(false);
        
        if (gameEngine.getPlayer() != null) {
            Inventory inventory = gameEngine.getPlayer().getInventory();
            JLabel slotLabel = new JLabel("📦 槽位: " + inventory.getUsedSlots() + "/" + inventory.getMaxSlots());
            slotLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            infoPanel.add(slotLabel);
        }
        
        JButton sellAllBtn = new JButton("💰 打开商店出售");
        sellAllBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        sellAllBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "请切换到「商店」标签页出售物品", "提示", JOptionPane.INFORMATION_MESSAGE);
        });
        infoPanel.add(sellAllBtn);
        
        add(infoPanel, BorderLayout.SOUTH);

        itemsContainer = new JPanel();
        itemsContainer.setLayout(new GridLayout(0, 4, 15, 15));
        itemsContainer.setOpaque(false);
        itemsContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        JScrollPane scrollPane = new JScrollPane(itemsContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "背包物品",
            javax.swing.border.TitledBorder.CENTER, javax.swing.border.TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 16)
        ));
        
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        itemsContainer.removeAll();
        
        if (gameEngine.getPlayer() == null) {
            JLabel emptyLabel = new JLabel("暂无数据", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 16));
            itemsContainer.add(emptyLabel);
            itemsContainer.revalidate();
            itemsContainer.repaint();
            return;
        }
        
        Inventory inventory = gameEngine.getPlayer().getInventory();
        Set<String> itemNames = inventory.getItemNames();
        
        if (itemNames.isEmpty()) {
            JLabel emptyLabel = new JLabel("背包空空如也...", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 16));
            itemsContainer.add(emptyLabel);
        } else {
            for (String itemName : itemNames) {
                int quantity = inventory.getItemCount(itemName);
                JPanel itemCard = createItemCard(itemName, quantity, getSellPrice(itemName));
                itemsContainer.add(itemCard);
            }
        }
        
        int totalSlots = inventory.getMaxSlots();
        int currentSlots = itemNames.size();
        int emptySlots = totalSlots - currentSlots;
        
        for (int i = 0; i < emptySlots; i++) {
            JPanel emptySlot = createEmptySlot();
            itemsContainer.add(emptySlot);
        }
        
        itemsContainer.revalidate();
        itemsContainer.repaint();
    }

    private JPanel createItemCard(String itemName, int quantity, int sellPrice) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(150, 120));

        JPanel iconPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
        iconPanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(getItemEmoji(itemName));
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        iconPanel.add(iconLabel);
        
        card.add(iconPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);
        
        JLabel nameLabel = new JLabel(itemName, JLabel.CENTER);
        nameLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel qtyLabel = new JLabel("数量: " + quantity, JLabel.CENTER);
        qtyLabel.setFont(new Font("微软雅黑", Font.PLAIN, 11));
        qtyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("售价: " + sellPrice + " 金/个", JLabel.CENTER);
        priceLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        priceLabel.setForeground(new Color(255, 140, 0));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(qtyLabel);
        infoPanel.add(Box.createVerticalStrut(2));
        infoPanel.add(priceLabel);
        
        card.add(infoPanel, BorderLayout.CENTER);

        card.setToolTipText("<html><b>" + itemName + "</b><br>数量: " + quantity + "<br>售价: " + sellPrice + " 金/个</html>");
        
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent evt) {
                if (SwingUtilities.isRightMouseButton(evt)) {
                    showItemMenu(itemName, quantity, sellPrice, card);
                }
            }
        });

        return card;
    }

    private JPanel createEmptySlot() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createDashedBorder(Color.LIGHT_GRAY),
            new EmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(new Color(245, 245, 245));
        card.setOpaque(true);
        card.setPreferredSize(new Dimension(150, 120));

        JLabel emptyLabel = new JLabel("📭 空", JLabel.CENTER);
        emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 14));
        emptyLabel.setForeground(Color.GRAY);
        
        card.add(emptyLabel, BorderLayout.CENTER);
        return card;
    }

    private void showItemMenu(String itemName, int quantity, int sellPrice, Component component) {
        if (sellPrice <= 0) {
            return;
        }
        
        JPopupMenu menu = new JPopupMenu();
        
        JMenuItem sellOne = new JMenuItem("💰 出售 1 个 (获得 " + sellPrice + " 金)");
        sellOne.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        sellOne.addActionListener(e -> {
            if (gameEngine.sellItem(itemName, 1)) {
                refresh();
                JOptionPane.showMessageDialog(this, "成功出售 1 个 " + itemName + "，获得 " + sellPrice + " 金币", "出售成功", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        menu.add(sellOne);
        
        if (quantity >= 5) {
            JMenuItem sellFive = new JMenuItem("💰 出售 5 个 (获得 " + (sellPrice * 5) + " 金)");
            sellFive.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            sellFive.addActionListener(e -> {
                if (gameEngine.sellItem(itemName, 5)) {
                    refresh();
                    JOptionPane.showMessageDialog(this, "成功出售 5 个 " + itemName + "，获得 " + (sellPrice * 5) + " 金币", "出售成功", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            menu.add(sellFive);
        }
        
        if (quantity > 1) {
            JMenuItem sellAll = new JMenuItem("💰 全部出售 (获得 " + (sellPrice * quantity) + " 金)");
            sellAll.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            sellAll.addActionListener(e -> {
                if (gameEngine.sellItem(itemName, quantity)) {
                    refresh();
                    JOptionPane.showMessageDialog(this, "成功出售 " + quantity + " 个 " + itemName + "，获得 " + (sellPrice * quantity) + " 金币", "出售成功", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            menu.add(sellAll);
        }
        
        menu.show(component, 0, component.getHeight());
    }

    private String getItemEmoji(String itemName) {
        if (itemName.contains("种子")) return "🌱";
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
        for (com.floatingisland.model.Crop.CropType type : com.floatingisland.model.Crop.CropType.values()) {
            if (type.getDisplayName().equals(itemName)) {
                return type.getSellPrice();
            }
        }
        for (com.floatingisland.model.Animal.AnimalType type : com.floatingisland.model.Animal.AnimalType.values()) {
            if (type.getProductName().equals(itemName)) {
                return type.getBaseProductValue();
            }
        }
        return 0;
    }
}
