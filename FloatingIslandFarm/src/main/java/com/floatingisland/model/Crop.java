package com.floatingisland.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Crop implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private CropType type;
    private int growthStage;
    private int maxGrowthStage;
    private int growthTime; // 每个阶段所需时间（秒）
    private int currentGrowthTime;
    private boolean isWatered;
    private int sellPrice;
    private int seedPrice;
    private String description;

    public enum CropType {
        STARFRUIT("星星果", "神秘的星空果实", 5, 10, 100, 50),
        MOONFLOWER("月光花", "在月光下绽放的花朵", 4, 8, 80, 40),
        CRYSTALMUSHROOM("水晶蘑菇", "闪闪发光的蘑菇", 3, 6, 60, 30),
        CLOUDBERRY("云莓", "生长在云朵中的浆果", 4, 12, 120, 60),
        RAINBOWCORN("彩虹玉米", "七彩的魔法玉米", 6, 15, 150, 75);

        private final String displayName;
        private final String description;
        private final int stages;
        private final int timePerStage;
        private final int sellPrice;
        private final int seedPrice;

        CropType(String displayName, String description, int stages, int timePerStage, int sellPrice, int seedPrice) {
            this.displayName = displayName;
            this.description = description;
            this.stages = stages;
            this.timePerStage = timePerStage;
            this.sellPrice = sellPrice;
            this.seedPrice = seedPrice;
        }

        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
        public int getStages() { return stages; }
        public int getTimePerStage() { return timePerStage; }
        public int getSellPrice() { return sellPrice; }
        public int getSeedPrice() { return seedPrice; }
    }

    public Crop(CropType type) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.name = type.getDisplayName();
        this.growthStage = 0;
        this.maxGrowthStage = type.getStages();
        this.growthTime = type.getTimePerStage();
        this.currentGrowthTime = 0;
        this.isWatered = false;
        this.sellPrice = type.getSellPrice();
        this.seedPrice = type.getSeedPrice();
        this.description = type.getDescription();
    }

    public void water() {
        this.isWatered = true;
    }

    public void grow(int seconds) {
        if (!isWatered || isMature()) return;
        
        currentGrowthTime += seconds;
        
        while (currentGrowthTime >= growthTime && !isMature()) {
            currentGrowthTime -= growthTime;
            growthStage++;
            isWatered = false; // 每个阶段需要重新浇水
        }
    }

    public boolean isMature() {
        return growthStage >= maxGrowthStage;
    }

    public double getGrowthProgress() {
        if (isMature()) return 1.0;
        return (growthStage + (double) currentGrowthTime / growthTime) / maxGrowthStage;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public CropType getType() { return type; }
    public int getGrowthStage() { return growthStage; }
    public int getMaxGrowthStage() { return maxGrowthStage; }
    public boolean isWatered() { return isWatered; }
    public int getSellPrice() { return sellPrice; }
    public int getSeedPrice() { return seedPrice; }
    public String getDescription() { return description; }
}
