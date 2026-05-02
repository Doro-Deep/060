package com.floatingisland.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Order implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String customerName;
    private List<OrderItem> items;
    private int totalReward;
    private int reputationReward;
    private int timeLimit; // 秒
    private int remainingTime;
    private boolean isCompleted;
    private boolean isExpired;

    public static class OrderItem implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String itemName;
        private ItemType itemType;
        private int quantity;
        private int unitPrice;

        public enum ItemType {
            CROP, ANIMAL_PRODUCT
        }

        public OrderItem(String itemName, ItemType itemType, int quantity, int unitPrice) {
            this.itemName = itemName;
            this.itemType = itemType;
            this.quantity = quantity;
            this.unitPrice = unitPrice;
        }

        public String getItemName() { return itemName; }
        public ItemType getItemType() { return itemType; }
        public int getQuantity() { return quantity; }
        public int getUnitPrice() { return unitPrice; }
        public int getTotalPrice() { return quantity * unitPrice; }
    }

    private static final String[] CUSTOMER_NAMES = {
        "星空商人", "云朵旅者", "彩虹收藏家", "月光公主", "水晶矮人",
        "风之精灵", "晨曦使者", "森林守护者", "海洋冒险者", "山岳巨人"
    };

    public Order(int difficultyLevel) {
        this.id = java.util.UUID.randomUUID().toString();
        this.customerName = generateCustomerName();
        this.items = generateOrderItems(difficultyLevel);
        this.totalReward = calculateTotalReward();
        this.reputationReward = calculateReputationReward();
        this.timeLimit = calculateTimeLimit(difficultyLevel);
        this.remainingTime = timeLimit;
        this.isCompleted = false;
        this.isExpired = false;
    }

    private String generateCustomerName() {
        Random random = new Random();
        return CUSTOMER_NAMES[random.nextInt(CUSTOMER_NAMES.length)];
    }

    private List<OrderItem> generateOrderItems(int difficultyLevel) {
        List<OrderItem> orderItems = new ArrayList<>();
        Random random = new Random();
        
        int itemCount = Math.min(1 + random.nextInt(difficultyLevel), 4);
        
        List<String> availableCrops = new ArrayList<>();
        for (Crop.CropType type : Crop.CropType.values()) {
            availableCrops.add(type.getDisplayName());
        }
        
        List<String> availableProducts = new ArrayList<>();
        for (Animal.AnimalType type : Animal.AnimalType.values()) {
            availableProducts.add(type.getProductName());
        }

        for (int i = 0; i < itemCount; i++) {
            boolean isCrop = random.nextBoolean();
            String itemName;
            int basePrice;
            OrderItem.ItemType itemType;
            
            if (isCrop && !availableCrops.isEmpty()) {
                itemName = availableCrops.get(random.nextInt(availableCrops.size()));
                basePrice = getCropBasePrice(itemName);
                itemType = OrderItem.ItemType.CROP;
            } else if (!availableProducts.isEmpty()) {
                itemName = availableProducts.get(random.nextInt(availableProducts.size()));
                basePrice = getProductBasePrice(itemName);
                itemType = OrderItem.ItemType.ANIMAL_PRODUCT;
            } else {
                continue;
            }
            
            int quantity = 1 + random.nextInt(Math.min(3, difficultyLevel));
            int unitPrice = (int)(basePrice * (1.2 + random.nextDouble() * 0.5));
            
            orderItems.add(new OrderItem(itemName, itemType, quantity, unitPrice));
        }
        
        return orderItems;
    }

    private int getCropBasePrice(String cropName) {
        for (Crop.CropType type : Crop.CropType.values()) {
            if (type.getDisplayName().equals(cropName)) {
                return type.getSellPrice();
            }
        }
        return 50;
    }

    private int getProductBasePrice(String productName) {
        for (Animal.AnimalType type : Animal.AnimalType.values()) {
            if (type.getProductName().equals(productName)) {
                return type.getBaseProductValue();
            }
        }
        return 30;
    }

    private int calculateTotalReward() {
        int total = 0;
        for (OrderItem item : items) {
            total += item.getTotalPrice();
        }
        return total;
    }

    private int calculateReputationReward() {
        return (int)(totalReward * 0.1) + items.size() * 5;
    }

    private int calculateTimeLimit(int difficultyLevel) {
        int baseTime = 120; // 2分钟基础时间
        return baseTime + items.size() * 30 + difficultyLevel * 20;
    }

    public void updateTime(int seconds) {
        if (isCompleted || isExpired) return;
        
        remainingTime -= seconds;
        if (remainingTime <= 0) {
            remainingTime = 0;
            isExpired = true;
        }
    }

    public void complete() {
        if (!isExpired) {
            isCompleted = true;
        }
    }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public List<OrderItem> getItems() { return new ArrayList<>(items); }
    public int getTotalReward() { return totalReward; }
    public int getReputationReward() { return reputationReward; }
    public int getTimeLimit() { return timeLimit; }
    public int getRemainingTime() { return remainingTime; }
    public boolean isCompleted() { return isCompleted; }
    public boolean isExpired() { return isExpired; }
    public boolean isActive() { return !isCompleted && !isExpired; }
}
