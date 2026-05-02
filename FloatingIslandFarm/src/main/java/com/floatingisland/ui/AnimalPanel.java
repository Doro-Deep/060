package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.Animal;
import com.floatingisland.model.Island;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class AnimalPanel extends JPanel {
    private GameEngine gameEngine;
    private List<AnimalSlotButton> slotButtons;

    public AnimalPanel(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.slotButtons = new ArrayList<>();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(255, 248, 220));

        JLabel titleLabel = new JLabel("🐑 牧场管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        infoPanel.setOpaque(false);
        
        if (gameEngine.getIsland() != null) {
            JLabel slotLabel = new JLabel("牧场槽位: " + gameEngine.getIsland().getUsedAnimalSlots() + "/" + 
                                          gameEngine.getIsland().getMaxAnimalSlots());
            slotLabel.setFont(new Font("微软雅黑", Font.BOLD, 14));
            infoPanel.add(slotLabel);
        }
        
        JButton buyAnimalBtn = new JButton("🛒 购买动物");
        buyAnimalBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        buyAnimalBtn.addActionListener(e -> showBuyAnimalDialog());
        infoPanel.add(buyAnimalBtn);
        
        add(infoPanel, BorderLayout.SOUTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        if (gameEngine.getIsland() != null) {
            for (int i = 0; i < gameEngine.getIsland().getMaxAnimalSlots(); i++) {
                AnimalSlotButton slotButton = new AnimalSlotButton(i);
                slotButtons.add(slotButton);
                gridPanel.add(slotButton);
            }
        }

        JScrollPane scrollPane = new JScrollPane(gridPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    private void showBuyAnimalDialog() {
        List<String> availableAnimals = new ArrayList<>();
        
        for (Animal.AnimalType type : Animal.AnimalType.values()) {
            availableAnimals.add(type.getDisplayName() + " (价格: " + type.getPurchasePrice() + "金币)");
        }

        String selected = (String) JOptionPane.showInputDialog(
            this,
            "选择要购买的动物:",
            "购买动物",
            JOptionPane.QUESTION_MESSAGE,
            null,
            availableAnimals.toArray(),
            availableAnimals.get(0)
        );

        if (selected != null) {
            String animalName = selected.split(" ")[0];
            Animal.AnimalType selectedType = null;
            
            for (Animal.AnimalType type : Animal.AnimalType.values()) {
                if (type.getDisplayName().equals(animalName)) {
                    selectedType = type;
                    break;
                }
            }
            
            if (selectedType != null) {
                if (gameEngine.buyAnimal(selectedType)) {
                    JOptionPane.showMessageDialog(this, "购买成功! 已添加到牧场。", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refresh();
                } else {
                    JOptionPane.showMessageDialog(this, "购买失败! 可能是金币不足或没有空槽位。", "失败", JOptionPane.WARNING_MESSAGE);
                }
            }
        }
    }

    public void refresh() {
        for (AnimalSlotButton button : slotButtons) {
            button.updateDisplay();
        }
        revalidate();
        repaint();
    }

    private class AnimalSlotButton extends JButton {
        private int slotIndex;
        private Island.AnimalSlot slot;

        public AnimalSlotButton(int index) {
            this.slotIndex = index;
            this.slot = gameEngine.getIsland() != null ? gameEngine.getIsland().getAnimalSlot(index) : null;
            
            setPreferredSize(new Dimension(220, 200));
            setFont(new Font("微软雅黑", Font.PLAIN, 11));
            setFocusPainted(false);
            setBorder(BorderFactory.createRaisedBevelBorder());
            
            addActionListener(e -> handleClick());
            
            updateDisplay();
        }

        public void updateDisplay() {
            this.slot = gameEngine.getIsland() != null ? gameEngine.getIsland().getAnimalSlot(slotIndex) : null;
            
            if (slot == null || !slot.isUnlocked()) {
                setText("🔒 未解锁");
                setBackground(Color.LIGHT_GRAY);
                setForeground(Color.GRAY);
                return;
            }

            if (slot.isEmpty()) {
                setText("🏠 空槽位\n点击下方按钮购买动物");
                setBackground(new Color(230, 230, 250));
                setForeground(Color.BLACK);
                return;
            }

            Animal animal = slot.getAnimal();
            String emoji = getAnimalEmoji(animal.getType());
            
            String status = emoji + " " + animal.getName() + "\n";
            status += "饥饿: " + getStatusBar(animal.getHunger(), animal.isHungry()) + "\n";
            status += "开心: " + getStatusBar(animal.getHappiness(), animal.isSad()) + "\n";
            status += "健康: " + getStatusBar(animal.getHealth(), animal.isSick()) + "\n";
            status += "产出进度: " + animal.getProductionProgress() + "%\n";
            
            if (animal.canProduce()) {
                status += "✨ 可以收集: " + animal.getProductName();
                setBackground(new Color(255, 215, 0));
            } else {
                setBackground(new Color(176, 224, 230));
            }
            
            if (animal.isHungry() || animal.isSad() || animal.isSick()) {
                setBackground(new Color(255, 192, 203));
            }

            setText(status);
            setForeground(Color.BLACK);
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

        private String getStatusBar(int value, boolean isWarning) {
            StringBuilder bar = new StringBuilder();
            bar.append("[");
            int filled = value / 10;
            for (int i = 0; i < 10; i++) {
                if (i < filled) {
                    bar.append(isWarning ? "💔" : "❤️");
                } else {
                    bar.append("  ");
                }
            }
            bar.append("] ").append(value).append("%");
            return bar.toString();
        }

        private void handleClick() {
            if (slot == null || !slot.isUnlocked()) {
                JOptionPane.showMessageDialog(this, "该槽位尚未解锁!", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (slot.isEmpty()) {
                showBuyAnimalDialog();
                return;
            }

            Animal animal = slot.getAnimal();
            
            String[] options = {"🍕 喂食", "🤗 抚摸", "🥚 收集产物", "取消"};
            int choice = JOptionPane.showOptionDialog(
                this,
                animal.getName() + " 的状态:\n" +
                "饥饿: " + animal.getHunger() + "%\n" +
                "开心: " + animal.getHappiness() + "%\n" +
                "健康: " + animal.getHealth() + "%\n" +
                (animal.canProduce() ? "✨ 可以收集: " + animal.getProductName() : "产出进度: " + animal.getProductionProgress() + "%"),
                "动物管理",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );

            switch (choice) {
                case 0: // 喂食
                    gameEngine.feedAnimal(slotIndex);
                    break;
                case 1: // 抚摸
                    gameEngine.petAnimal(slotIndex);
                    break;
                case 2: // 收集产物
                    if (animal.canProduce()) {
                        gameEngine.collectAnimalProduct(slotIndex);
                    } else {
                        JOptionPane.showMessageDialog(this, 
                            "还不能收集哦! 产出进度: " + animal.getProductionProgress() + "%",
                            "提示",
                            JOptionPane.WARNING_MESSAGE);
                    }
                    break;
            }
        }
    }
}
