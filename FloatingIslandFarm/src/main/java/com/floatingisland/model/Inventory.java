package com.floatingisland.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class Inventory implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Map<String, Integer> items;
    private int maxSlots;
    private int usedSlots;

    public Inventory() {
        this.items = new HashMap<>();
        this.maxSlots = 20;
        this.usedSlots = 0;
    }

    public Inventory(int maxSlots) {
        this.items = new HashMap<>();
        this.maxSlots = maxSlots;
        this.usedSlots = 0;
    }

    public boolean addItem(String itemName, int quantity) {
        if (items.containsKey(itemName)) {
            items.put(itemName, items.get(itemName) + quantity);
            return true;
        } else {
            if (usedSlots < maxSlots) {
                items.put(itemName, quantity);
                usedSlots++;
                return true;
            }
            return false;
        }
    }

    public boolean removeItem(String itemName, int quantity) {
        if (!items.containsKey(itemName)) return false;
        
        int currentAmount = items.get(itemName);
        if (currentAmount < quantity) return false;
        
        if (currentAmount == quantity) {
            items.remove(itemName);
            usedSlots--;
        } else {
            items.put(itemName, currentAmount - quantity);
        }
        return true;
    }

    public int getItemCount(String itemName) {
        return items.getOrDefault(itemName, 0);
    }

    public boolean hasItem(String itemName, int quantity) {
        return getItemCount(itemName) >= quantity;
    }

    public Set<String> getItemNames() {
        return items.keySet();
    }

    public int getTotalItems() {
        int total = 0;
        for (int count : items.values()) {
            total += count;
        }
        return total;
    }

    public int getAvailableSlots() {
        return maxSlots - usedSlots;
    }

    public void expandSlots(int additionalSlots) {
        this.maxSlots += additionalSlots;
    }

    public int getMaxSlots() { return maxSlots; }
    public int getUsedSlots() { return usedSlots; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Inventory: ");
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            sb.append(entry.getKey()).append(" x").append(entry.getValue()).append(", ");
        }
        return sb.toString();
    }
}
