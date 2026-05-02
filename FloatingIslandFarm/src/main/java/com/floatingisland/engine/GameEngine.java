package com.floatingisland.engine;

import com.floatingisland.model.*;
import com.floatingisland.util.SaveManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class GameEngine {
    private Player player;
    private Island island;
    private List<Order> activeOrders;
    private List<Order> completedOrders;
    private long totalPlayTime;
    private String currentSaveName;
    private Timer gameTimer;
    private boolean isRunning;
    private List<GameListener> listeners;
    private int orderTimer;
    private static final int ORDER_GENERATION_INTERVAL = 60; // 每60秒生成新订单

    public interface GameListener {
        void onGameUpdate();
        void onOrderCompleted(Order order);
        void onOrderExpired(Order order);
        void onCropHarvested(Crop crop);
        void onAnimalProductCollected(Animal animal, String product);
        void onLevelUp(int newLevel);
    }

    public GameEngine() {
        this.activeOrders = new ArrayList<>();
        this.completedOrders = new ArrayList<>();
        this.totalPlayTime = 0;
        this.isRunning = false;
        this.listeners = new ArrayList<>();
        this.orderTimer = 0;
    }

    public void newGame(String playerName) {
        this.player = new Player(playerName);
        this.island = new Island("漂浮岛");
        this.activeOrders.clear();
        this.completedOrders.clear();
        this.totalPlayTime = 0;
        this.currentSaveName = playerName + "_" + System.currentTimeMillis();
        
        generateInitialOrders();
    }

    public boolean loadGame(String saveName) {
        SaveManager.GameSave save = SaveManager.loadGame(saveName);
        if (save == null) return false;
        
        this.player = save.getPlayer();
        this.island = save.getIsland();
        this.activeOrders = save.getActiveOrders() != null ? save.getActiveOrders() : new ArrayList<>();
        this.completedOrders = new ArrayList<>();
        this.totalPlayTime = save.getTotalPlayTime();
        this.currentSaveName = saveName;
        
        return true;
    }

    public boolean saveGame() {
        if (currentSaveName == null || player == null || island == null) {
            return false;
        }
        return SaveManager.saveGame(player, island, activeOrders, totalPlayTime, currentSaveName);
    }

    public boolean saveGameAs(String saveName) {
        if (player == null || island == null) {
            return false;
        }
        this.currentSaveName = saveName;
        return SaveManager.saveGame(player, island, activeOrders, totalPlayTime, saveName);
    }

    public void startGameLoop() {
        if (isRunning) return;
        
        isRunning = true;
        gameTimer = new Timer(true);
        
        gameTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateGame(1); // 每秒更新一次
            }
        }, 1000, 1000);
    }

    public void stopGameLoop() {
        if (gameTimer != null) {
            gameTimer.cancel();
            gameTimer = null;
        }
        isRunning = false;
    }

    private void updateGame(int seconds) {
        totalPlayTime += seconds;
        island.update(seconds);
        
        for (Order order : new ArrayList<>(activeOrders)) {
            order.updateTime(seconds);
            if (order.isExpired()) {
                activeOrders.remove(order);
                notifyOrderExpired(order);
            }
        }
        
        orderTimer += seconds;
        if (orderTimer >= ORDER_GENERATION_INTERVAL) {
            orderTimer = 0;
            if (activeOrders.size() < 5) {
                generateNewOrder();
            }
        }
        
        notifyGameUpdate();
    }

    private void generateInitialOrders() {
        for (int i = 0; i < 3; i++) {
            generateNewOrder();
        }
    }

    private void generateNewOrder() {
        int difficulty = Math.min(5, player.getLevel());
        Order newOrder = new Order(difficulty);
        activeOrders.add(newOrder);
    }

    public boolean buySeed(Crop.CropType cropType, int quantity) {
        String seedName = cropType.getDisplayName() + "种子";
        Inventory inventory = player.getInventory();
        
        boolean canAdd = inventory.hasItem(seedName, 1) || 
                        (inventory.getUsedSlots() < inventory.getMaxSlots());
        
        if (!canAdd) {
            return false;
        }
        
        int totalCost = cropType.getSeedPrice() * quantity;
        if (player.spendGold(totalCost)) {
            boolean added = inventory.addItem(seedName, quantity);
            if (added) {
                player.addExperience(5);
                notifyGameUpdate();
                return true;
            } else {
                player.addGold(totalCost);
            }
        }
        return false;
    }

    public boolean plantCrop(int slotIndex, String seedName) {
        if (player.getInventory().hasItem(seedName, 1)) {
            Crop.CropType cropType = getCropTypeFromSeedName(seedName);
            if (cropType == null) return false;
            
            Crop crop = new Crop(cropType);
            if (island.plantCrop(slotIndex, crop)) {
                player.getInventory().removeItem(seedName, 1);
                player.addExperience(10);
                notifyGameUpdate();
                return true;
            }
        }
        return false;
    }

    public boolean waterCrop(int slotIndex) {
        Island.FarmSlot slot = island.getFarmSlot(slotIndex);
        if (slot != null && slot.getCrop() != null && !slot.getCrop().isWatered()) {
            slot.getCrop().water();
            notifyGameUpdate();
            return true;
        }
        return false;
    }

    public Crop harvestCrop(int slotIndex) {
        Crop harvested = island.harvestCrop(slotIndex);
        if (harvested != null) {
            player.getInventory().addItem(harvested.getName(), 1);
            player.addExperience(20);
            notifyCropHarvested(harvested);
            notifyGameUpdate();
        }
        return harvested;
    }

    public boolean buyAnimal(Animal.AnimalType animalType) {
        int cost = animalType.getPurchasePrice();
        if (player.spendGold(cost)) {
            Animal animal = new Animal(animalType);
            
            for (int i = 0; i < island.getMaxAnimalSlots(); i++) {
                Island.AnimalSlot slot = island.getAnimalSlot(i);
                if (slot != null && slot.isUnlocked() && slot.isEmpty()) {
                    if (island.addAnimal(i, animal)) {
                        player.addExperience(15);
                        notifyGameUpdate();
                        return true;
                    }
                }
            }
            player.addGold(cost); // 退款
        }
        return false;
    }

    public boolean feedAnimal(int slotIndex) {
        Island.AnimalSlot slot = island.getAnimalSlot(slotIndex);
        if (slot != null && slot.getAnimal() != null) {
            slot.getAnimal().feed();
            player.addExperience(5);
            notifyGameUpdate();
            return true;
        }
        return false;
    }

    public boolean petAnimal(int slotIndex) {
        Island.AnimalSlot slot = island.getAnimalSlot(slotIndex);
        if (slot != null && slot.getAnimal() != null) {
            slot.getAnimal().pet();
            notifyGameUpdate();
            return true;
        }
        return false;
    }

    public String collectAnimalProduct(int slotIndex) {
        Island.AnimalSlot slot = island.getAnimalSlot(slotIndex);
        if (slot != null && slot.getAnimal() != null && slot.getAnimal().canProduce()) {
            String product = slot.getAnimal().collectProduct();
            if (product != null) {
                int value = slot.getAnimal().getProductValue();
                player.getInventory().addItem(product, 1);
                player.addExperience(10);
                notifyAnimalProductCollected(slot.getAnimal(), product);
                notifyGameUpdate();
            }
            return product;
        }
        return null;
    }

    public boolean completeOrder(String orderId) {
        Order targetOrder = null;
        for (Order order : activeOrders) {
            if (order.getId().equals(orderId)) {
                targetOrder = order;
                break;
            }
        }
        
        if (targetOrder == null || targetOrder.isExpired() || targetOrder.isCompleted()) {
            return false;
        }
        
        for (Order.OrderItem item : targetOrder.getItems()) {
            if (!player.getInventory().hasItem(item.getItemName(), item.getQuantity())) {
                return false;
            }
        }
        
        for (Order.OrderItem item : targetOrder.getItems()) {
            player.getInventory().removeItem(item.getItemName(), item.getQuantity());
        }
        
        player.addGold(targetOrder.getTotalReward());
        player.addReputation(targetOrder.getReputationReward());
        player.addExperience(targetOrder.getTotalReward() / 10);
        targetOrder.complete();
        
        activeOrders.remove(targetOrder);
        completedOrders.add(targetOrder);
        
        notifyOrderCompleted(targetOrder);
        notifyGameUpdate();
        return true;
    }

    public boolean sellItem(String itemName, int quantity) {
        if (player.getInventory().hasItem(itemName, quantity)) {
            int price = getSellPrice(itemName) * quantity;
            if (price > 0) {
                player.getInventory().removeItem(itemName, quantity);
                player.addGold(price);
                player.addExperience(3);
                notifyGameUpdate();
                return true;
            }
        }
        return false;
    }

    public boolean upgradeIsland() {
        if (player.spendGold(island.getUpgradeCost())) {
            island.upgrade();
            player.addExperience(50);
            notifyGameUpdate();
            return true;
        }
        return false;
    }

    private Crop.CropType getCropTypeFromSeedName(String seedName) {
        for (Crop.CropType type : Crop.CropType.values()) {
            if ((type.getDisplayName() + "种子").equals(seedName)) {
                return type;
            }
        }
        return null;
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

    public void addGameListener(GameListener listener) {
        listeners.add(listener);
    }

    public void removeGameListener(GameListener listener) {
        listeners.remove(listener);
    }

    private void notifyGameUpdate() {
        for (GameListener listener : listeners) {
            listener.onGameUpdate();
        }
    }

    private void notifyOrderCompleted(Order order) {
        for (GameListener listener : listeners) {
            listener.onOrderCompleted(order);
        }
    }

    private void notifyOrderExpired(Order order) {
        for (GameListener listener : listeners) {
            listener.onOrderExpired(order);
        }
    }

    private void notifyCropHarvested(Crop crop) {
        for (GameListener listener : listeners) {
            listener.onCropHarvested(crop);
        }
    }

    private void notifyAnimalProductCollected(Animal animal, String product) {
        for (GameListener listener : listeners) {
            listener.onAnimalProductCollected(animal, product);
        }
    }

    public Player getPlayer() { return player; }
    public Island getIsland() { return island; }
    public List<Order> getActiveOrders() { return new ArrayList<>(activeOrders); }
    public List<Order> getCompletedOrders() { return new ArrayList<>(completedOrders); }
    public long getTotalPlayTime() { return totalPlayTime; }
    public String getCurrentSaveName() { return currentSaveName; }
    public boolean isRunning() { return isRunning; }
}
