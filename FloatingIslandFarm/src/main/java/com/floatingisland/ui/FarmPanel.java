package com.floatingisland.ui;

import com.floatingisland.engine.GameEngine;
import com.floatingisland.model.Crop;
import com.floatingisland.model.Island;
import com.floatingisland.model.Inventory;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class FarmPanel extends JPanel {
    private GameEngine gameEngine;
    private List<FarmSlotButton> slotButtons;

    public FarmPanel(GameEngine gameEngine) {
        this.gameEngine = gameEngine;
        this.slotButtons = new ArrayList<>();
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setBackground(new Color(240, 255, 240));

        JLabel titleLabel = new JLabel("🌾 农田管理", JLabel.CENTER);
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 24));
        add(titleLabel, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 20, 20));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        if (gameEngine.getIsland() != null) {
            for (int i = 0; i < gameEngine.getIsland().getMaxFarmSlots(); i++) {
                FarmSlotButton slotButton = new FarmSlotButton(i);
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

    public void refresh() {
        for (FarmSlotButton button : slotButtons) {
            button.updateDisplay();
        }
        revalidate();
        repaint();
    }

    private class FarmSlotButton extends JButton {
        private int slotIndex;
        private Island.FarmSlot slot;

        public FarmSlotButton(int index) {
            this.slotIndex = index;
            this.slot = gameEngine.getIsland() != null ? gameEngine.getIsland().getFarmSlot(index) : null;
            
            setPreferredSize(new Dimension(200, 200));
            setFont(new Font("微软雅黑", Font.PLAIN, 12));
            setFocusPainted(false);
            setBorder(BorderFactory.createRaisedBevelBorder());
            
            addActionListener(e -> handleClick());
            
            updateDisplay();
        }

        public void updateDisplay() {
            this.slot = gameEngine.getIsland() != null ? gameEngine.getIsland().getFarmSlot(slotIndex) : null;
            
            if (slot == null || !slot.isUnlocked()) {
                setText("🔒 未解锁");
                setBackground(Color.LIGHT_GRAY);
                setForeground(Color.GRAY);
                return;
            }

            if (slot.isEmpty()) {
                setText("🌱 空地\n点击种植");
                setBackground(new Color(222, 184, 135));
                setForeground(Color.BLACK);
                return;
            }

            Crop crop = slot.getCrop();
            double progress = crop.getGrowthProgress();
            int progressPercent = (int)(progress * 100);

            String status = "";
            Color bgColor;

            if (crop.isMature()) {
                status = "🌾 " + crop.getName() + "\n成熟了!\n点击收获";
                bgColor = new Color(255, 215, 0);
            } else if (!crop.isWatered()) {
                status = "🌱 " + crop.getName() + "\n阶段: " + crop.getGrowthStage() + "/" + crop.getMaxGrowthStage() +
                         "\n进度: " + progressPercent + "%\n💧 需要浇水!";
                bgColor = new Color(244, 164, 96);
            } else {
                status = "🌱 " + crop.getName() + "\n阶段: " + crop.getGrowthStage() + "/" + crop.getMaxGrowthStage() +
                         "\n进度: " + progressPercent + "%\n💧 已浇水";
                bgColor = new Color(144, 238, 144);
            }

            setText(status);
            setBackground(bgColor);
            setForeground(Color.BLACK);
        }

        private void handleClick() {
            if (slot == null || !slot.isUnlocked()) {
                JOptionPane.showMessageDialog(this, "该地块尚未解锁!", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (slot.isEmpty()) {
                showPlantDialog();
            } else {
                Crop crop = slot.getCrop();
                if (crop.isMature()) {
                    gameEngine.harvestCrop(slotIndex);
                } else if (!crop.isWatered()) {
                    gameEngine.waterCrop(slotIndex);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "作物正在生长中...\n当前进度: " + (int)(crop.getGrowthProgress() * 100) + "%",
                        "作物状态",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        }

        private void showPlantDialog() {
            Inventory inventory = gameEngine.getPlayer().getInventory();
            List<String> availableSeeds = new ArrayList<>();
            
            for (Crop.CropType type : Crop.CropType.values()) {
                String seedName = type.getDisplayName() + "种子";
                if (inventory.hasItem(seedName, 1)) {
                    availableSeeds.add(seedName + " (库存: " + inventory.getItemCount(seedName) + ")");
                }
            }

            if (availableSeeds.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "背包中没有种子!\n请先去商店购买。",
                    "提示",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            String selected = (String) JOptionPane.showInputDialog(
                this,
                "选择要种植的种子:",
                "种植作物",
                JOptionPane.QUESTION_MESSAGE,
                null,
                availableSeeds.toArray(),
                availableSeeds.get(0)
            );

            if (selected != null) {
                String seedName = selected.split(" ")[0];
                gameEngine.plantCrop(slotIndex, seedName);
            }
        }
    }
}
