package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.Inventory;
import com.floatingisland.model.Order;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;

public class OrderPanel extends JPanel {
    private GameEngine gameEngine;
    private JPanel ordersContainer;

    public OrderPanel(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(255, 250, 240));

        JLabel titleLabel = new JLabel("📋 订单系统", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        infoPanel.setOpaque(false);
        
        JLabel infoLabel = new JLabel("💡 提示: 完成订单可获得金币和声望奖励!");
        infoLabel.setFont(new Font("微软雅黑", Font.ITALIC, 14));
        infoPanel.add(infoLabel);
        
        add(infoPanel, BorderLayout.SOUTH);

        ordersContainer = new JPanel();
        ordersContainer.setLayout(new BoxLayout(ordersContainer, BoxLayout.Y_AXIS));
        ordersContainer.setOpaque(false);
        ordersContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane scrollPane = new JScrollPane(ordersContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createEtchedBorder(), "当前订单",
            TitledBorder.CENTER, TitledBorder.TOP,
            new Font("微软雅黑", Font.BOLD, 16)
        ));
        
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        ordersContainer.removeAll();
        
        List<Order> activeOrders = gameEngine.getActiveOrders();
        Inventory inventory = gameEngine.getPlayer() != null ? gameEngine.getPlayer().getInventory() : null;
        
        if (activeOrders.isEmpty()) {
            JLabel emptyLabel = new JLabel("暂无订单，新订单将在60秒后生成...", JLabel.CENTER);
            emptyLabel.setFont(new Font("微软雅黑", Font.ITALIC, 16));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            ordersContainer.add(Box.createVerticalGlue());
            ordersContainer.add(emptyLabel);
            ordersContainer.add(Box.createVerticalGlue());
        } else {
            for (Order order : activeOrders) {
                JPanel orderPanel = createOrderCard(order, inventory);
                ordersContainer.add(orderPanel);
                ordersContainer.add(Box.createRigidArea(new Dimension(0, 15)));
            }
        }
        
        ordersContainer.revalidate();
        ordersContainer.repaint();
    }

    private JPanel createOrderCard(Order order, Inventory inventory) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(getTimeWarningColor(order), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);
        card.setOpaque(true);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        
        JLabel customerLabel = new JLabel("👤 " + order.getCustomerName());
        customerLabel.setFont(new Font("微软雅黑", Font.BOLD, 16));
        headerPanel.add(customerLabel, BorderLayout.WEST);
        
        JLabel timeLabel = new JLabel(formatTime(order.getRemainingTime()));
        timeLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
        timeLabel.setForeground(getTimeWarningColor(order));
        headerPanel.add(timeLabel, BorderLayout.EAST);
        
        card.add(headerPanel, BorderLayout.NORTH);

        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        boolean canComplete = true;
        for (Order.OrderItem item : order.getItems()) {
            JPanel itemRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            itemRow.setOpaque(false);
            
            String itemName = item.getItemName();
            int required = item.getQuantity();
            int owned = inventory != null ? inventory.getItemCount(itemName) : 0;
            
            JLabel itemLabel = new JLabel("📦 " + itemName + " x" + required);
            itemLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            
            JLabel ownedLabel = new JLabel("(拥有: " + owned + ")");
            ownedLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
            
            if (owned >= required) {
                ownedLabel.setForeground(new Color(34, 139, 34));
                ownedLabel.setText("(拥有: " + owned + " ✓)");
            } else {
                ownedLabel.setForeground(Color.RED);
                ownedLabel.setText("(拥有: " + owned + " ✗)");
                canComplete = false;
            }
            
            JLabel priceLabel = new JLabel("单价: " + item.getUnitPrice() + "金");
            priceLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            priceLabel.setForeground(Color.GRAY);
            
            itemRow.add(itemLabel);
            itemRow.add(ownedLabel);
            itemRow.add(priceLabel);
            
            itemsPanel.add(itemRow);
        }
        
        card.add(itemsPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        
        JPanel rewardPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        rewardPanel.setOpaque(false);
        
        JLabel goldReward = new JLabel("💰 奖励: " + order.getTotalReward() + " 金币");
        goldReward.setFont(new Font("微软雅黑", Font.BOLD, 14));
        goldReward.setForeground(new Color(255, 140, 0));
        
        JLabel repReward = new JLabel("⭐ 声望: +" + order.getReputationReward());
        repReward.setFont(new Font("微软雅黑", Font.BOLD, 14));
        repReward.setForeground(new Color(138, 43, 226));
        
        rewardPanel.add(goldReward);
        rewardPanel.add(repReward);
        
        footerPanel.add(rewardPanel, BorderLayout.WEST);
        
        JButton completeBtn = new JButton("✅ 完成订单");
        completeBtn.setFont(new Font("微软雅黑", Font.BOLD, 12));
        completeBtn.setEnabled(canComplete);
        
        if (canComplete) {
            completeBtn.setBackground(new Color(144, 238, 144));
            completeBtn.addActionListener(e -> {
                if (gameEngine.completeOrder(order.getId())) {
                    refresh();
                }
            });
        } else {
            completeBtn.setBackground(Color.LIGHT_GRAY);
            completeBtn.setToolTipText("物品不足，无法完成订单");
        }
        
        footerPanel.add(completeBtn, BorderLayout.EAST);
        
        card.add(footerPanel, BorderLayout.SOUTH);

        return card;
    }

    private String formatTime(int seconds) {
        if (seconds <= 0) return "⏰ 已过期!";
        
        int mins = seconds / 60;
        int secs = seconds % 60;
        
        if (mins > 0) {
            return "⏱️ " + mins + "分" + secs + "秒";
        } else {
            return "⏱️ " + secs + "秒";
        }
    }

    private Color getTimeWarningColor(Order order) {
        int remaining = order.getRemainingTime();
        if (remaining <= 0) {
            return Color.RED;
        } else if (remaining <= 30) {
            return new Color(255, 140, 0);
        } else if (remaining <= 60) {
            return new Color(255, 200, 0);
        } else {
            return new Color(34, 139, 34);
        }
    }
}
