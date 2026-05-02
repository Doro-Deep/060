package com.floatingisland.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Island implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private int level;
    private int maxFarmSlots;
    private int usedFarmSlots;
    private int maxAnimalSlots;
    private int usedAnimalSlots;
    private List<FarmSlot> farmSlots;
    private List<AnimalSlot> animalSlots;
    private int upgradeCost;

    public static class FarmSlot implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private int index;
        private boolean isUnlocked;
        private Crop crop;

        public FarmSlot(int index, boolean isUnlocked) {
            this.index = index;
            this.isUnlocked = isUnlocked;
            this.crop = null;
        }

        public int getIndex() { return index; }
        public boolean isUnlocked() { return isUnlocked; }
        public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
        public Crop getCrop() { return crop; }
        public void setCrop(Crop crop) { this.crop = crop; }
        public boolean isEmpty() { return crop == null; }
        public boolean hasMatureCrop() { return crop != null && crop.isMature(); }
    }

    public static class AnimalSlot implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private int index;
        private boolean isUnlocked;
        private Animal animal;

        public AnimalSlot(int index, boolean isUnlocked) {
            this.index = index;
            this.isUnlocked = isUnlocked;
            this.animal = null;
        }

        public int getIndex() { return index; }
        public boolean isUnlocked() { return isUnlocked; }
        public void setUnlocked(boolean unlocked) { isUnlocked = unlocked; }
        public Animal getAnimal() { return animal; }
        public void setAnimal(Animal animal) { this.animal = animal; }
        public boolean isEmpty() { return animal == null; }
    }

    public Island(String name) {
        this.id = java.util.UUID.randomUUID().toString();
        this.name = name;
        this.level = 1;
        this.maxFarmSlots = 6;
        this.usedFarmSlots = 0;
        this.maxAnimalSlots = 3;
        this.usedAnimalSlots = 0;
        this.upgradeCost = 500;
        
        this.farmSlots = new ArrayList<>();
        for (int i = 0; i < maxFarmSlots; i++) {
            farmSlots.add(new FarmSlot(i, true));
        }
        
        this.animalSlots = new ArrayList<>();
        for (int i = 0; i < maxAnimalSlots; i++) {
            animalSlots.add(new AnimalSlot(i, true));
        }
    }

    public boolean plantCrop(int slotIndex, Crop crop) {
        if (slotIndex < 0 || slotIndex >= farmSlots.size()) return false;
        FarmSlot slot = farmSlots.get(slotIndex);
        
        if (!slot.isUnlocked() || !slot.isEmpty()) return false;
        
        slot.setCrop(crop);
        usedFarmSlots++;
        return true;
    }

    public Crop harvestCrop(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= farmSlots.size()) return null;
        FarmSlot slot = farmSlots.get(slotIndex);
        
        if (!slot.isUnlocked() || slot.isEmpty() || !slot.hasMatureCrop()) return null;
        
        Crop harvested = slot.getCrop();
        slot.setCrop(null);
        usedFarmSlots--;
        return harvested;
    }

    public boolean addAnimal(int slotIndex, Animal animal) {
        if (slotIndex < 0 || slotIndex >= animalSlots.size()) return false;
        AnimalSlot slot = animalSlots.get(slotIndex);
        
        if (!slot.isUnlocked() || !slot.isEmpty()) return false;
        
        slot.setAnimal(animal);
        usedAnimalSlots++;
        return true;
    }

    public boolean upgrade() {
        level++;
        maxFarmSlots += 2;
        maxAnimalSlots += 1;
        upgradeCost = (int)(upgradeCost * 1.5);
        
        for (int i = farmSlots.size(); i < maxFarmSlots; i++) {
            farmSlots.add(new FarmSlot(i, true));
        }
        
        for (int i = animalSlots.size(); i < maxAnimalSlots; i++) {
            animalSlots.add(new AnimalSlot(i, true));
        }
        
        return true;
    }

    public void update(int seconds) {
        for (FarmSlot slot : farmSlots) {
            if (slot.getCrop() != null) {
                slot.getCrop().grow(seconds);
            }
        }
        
        for (AnimalSlot slot : animalSlots) {
            if (slot.getAnimal() != null) {
                slot.getAnimal().update(seconds);
            }
        }
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getLevel() { return level; }
    public int getMaxFarmSlots() { return maxFarmSlots; }
    public int getUsedFarmSlots() { return usedFarmSlots; }
    public int getMaxAnimalSlots() { return maxAnimalSlots; }
    public int getUsedAnimalSlots() { return usedAnimalSlots; }
    public List<FarmSlot> getFarmSlots() { return new ArrayList<>(farmSlots); }
    public List<AnimalSlot> getAnimalSlots() { return new ArrayList<>(animalSlots); }
    public FarmSlot getFarmSlot(int index) {
        if (index >= 0 && index < farmSlots.size()) return farmSlots.get(index);
        return null;
    }
    public AnimalSlot getAnimalSlot(int index) {
        if (index >= 0 && index < animalSlots.size()) return animalSlots.get(index);
        return null;
    }
    public int getUpgradeCost() { return upgradeCost; }
}
