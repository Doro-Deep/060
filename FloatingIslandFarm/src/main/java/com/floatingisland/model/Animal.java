package com.floatingisland.model;

import java.io.Serializable;

public class Animal implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private AnimalType type;
    private int hunger; // 0-100，0=饿，100=饱
    private int happiness; // 0-100，0=不开心，100=开心
    private int health; // 0-100，0=生病，100=健康
    private int productionTimer; // 距离下一次产出的时间（秒）
    private int productionInterval; // 产出间隔（秒）
    private boolean canProduce;
    private int productValue;
    private String productName;

    public enum AnimalType {
        CLOUDSHEEP("云朵羊", "长出棉花的可爱小羊", 60, 30, 40, "云朵棉花"),
        STARCOW("星空牛", "能产出星空牛奶的神奇奶牛", 90, 45, 60, "星空牛奶"),
        RAINBOWCHICKEN("彩虹鸡", "下彩色蛋的神奇小鸡", 45, 20, 25, "彩虹蛋"),
        GOLDENBEE("黄金蜂", "产出金色蜂蜜的勤劳小蜜蜂", 30, 15, 35, "金色蜂蜜");

        private final String displayName;
        private final String description;
        private final int productionInterval;
        private final int baseProductValue;
        private final int purchasePrice;
        private final String productName;

        AnimalType(String displayName, String description, int productionInterval, int baseProductValue, int purchasePrice, String productName) {
            this.displayName = displayName;
            this.description = description;
            this.productionInterval = productionInterval;
            this.baseProductValue = baseProductValue;
            this.purchasePrice = purchasePrice;
            this.productName = productName;
        }

        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
        public int getProductionInterval() { return productionInterval; }
        public int getBaseProductValue() { return baseProductValue; }
        public int getPurchasePrice() { return purchasePrice; }
        public String getProductName() { return productName; }
    }

    public Animal(AnimalType type) {
        this.id = java.util.UUID.randomUUID().toString();
        this.type = type;
        this.name = type.getDisplayName();
        this.hunger = 80;
        this.happiness = 70;
        this.health = 100;
        this.productionInterval = type.getProductionInterval();
        this.productionTimer = 0;
        this.canProduce = false;
        this.productValue = type.getBaseProductValue();
        this.productName = type.getProductName();
    }

    public void feed() {
        hunger = Math.min(100, hunger + 30);
        happiness = Math.min(100, happiness + 5);
    }

    public void pet() {
        happiness = Math.min(100, happiness + 15);
        health = Math.min(100, health + 2);
    }

    public void update(int seconds) {
        hunger = Math.max(0, hunger - seconds / 5);
        if (hunger < 30) {
            happiness = Math.max(0, happiness - seconds / 10);
            health = Math.max(0, health - seconds / 20);
        }

        if (hunger > 50 && happiness > 50 && health > 50) {
            productionTimer += seconds;
            if (productionTimer >= productionInterval) {
                canProduce = true;
                productionTimer = 0;
            }
        }
    }

    public String collectProduct() {
        if (canProduce) {
            canProduce = false;
            happiness = Math.min(100, happiness + 5);
            return productName;
        }
        return null;
    }

    public int getProductValue() {
        double bonus = 1.0;
        if (happiness > 80) bonus += 0.3;
        else if (happiness > 50) bonus += 0.1;
        if (health > 80) bonus += 0.2;
        else if (health > 50) bonus += 0.1;
        return (int)(productValue * bonus);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public AnimalType getType() { return type; }
    public int getHunger() { return hunger; }
    public int getHappiness() { return happiness; }
    public int getHealth() { return health; }
    public boolean isHungry() { return hunger < 30; }
    public boolean isSad() { return happiness < 30; }
    public boolean isSick() { return health < 50; }
    public boolean canProduce() { return canProduce; }
    public int getProductionProgress() { return (productionTimer * 100) / productionInterval; }
    public String getProductName() { return productName; }
    public int getPurchasePrice() { return type.getPurchasePrice(); }
}
