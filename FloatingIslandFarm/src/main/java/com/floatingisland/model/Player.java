package com.floatingisland.model;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private int gold;
    private int reputation;
    private int level;
    private int experience;
    private int experienceToNextLevel;
    private Inventory inventory;

    public Player(String name) {
        this.name = name;
        this.gold = 500;
        this.reputation = 0;
        this.level = 1;
        this.experience = 0;
        this.experienceToNextLevel = 100;
        this.inventory = new Inventory();
    }

    public void addGold(int amount) {
        this.gold += amount;
    }

    public boolean spendGold(int amount) {
        if (this.gold >= amount) {
            this.gold -= amount;
            return true;
        }
        return false;
    }

    public void addReputation(int amount) {
        this.reputation += amount;
    }

    public void addExperience(int amount) {
        this.experience += amount;
        checkLevelUp();
    }

    private void checkLevelUp() {
        while (experience >= experienceToNextLevel) {
            experience -= experienceToNextLevel;
            level++;
            experienceToNextLevel = calculateExperienceToNextLevel();
            gold += 100; // 升级奖励
        }
    }

    private int calculateExperienceToNextLevel() {
        return 100 + (level - 1) * 50;
    }

    public String getName() { return name; }
    public int getGold() { return gold; }
    public int getReputation() { return reputation; }
    public int getLevel() { return level; }
    public int getExperience() { return experience; }
    public int getExperienceToNextLevel() { return experienceToNextLevel; }
    public Inventory getInventory() { return inventory; }
}
