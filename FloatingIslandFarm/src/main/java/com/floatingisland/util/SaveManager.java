package com.floatingisland.util;

import com.floatingisland.model.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class SaveManager {
    private static final String SAVE_DIR = "saves";
    private static final String SAVE_EXTENSION = ".dat";
    private static final String SAVE_INFO_FILE = "save_info.txt";

    public static class GameSave implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private Player player;
        private Island island;
        private List<Order> activeOrders;
        private long totalPlayTime;
        private String saveName;
        private long saveDate;

        public GameSave(Player player, Island island, List<Order> activeOrders, long totalPlayTime, String saveName) {
            this.player = player;
            this.island = island;
            this.activeOrders = activeOrders;
            this.totalPlayTime = totalPlayTime;
            this.saveName = saveName;
            this.saveDate = System.currentTimeMillis();
        }

        public Player getPlayer() { return player; }
        public Island getIsland() { return island; }
        public List<Order> getActiveOrders() { return activeOrders; }
        public long getTotalPlayTime() { return totalPlayTime; }
        public String getSaveName() { return saveName; }
        public long getSaveDate() { return saveDate; }
    }

    public static boolean saveGame(Player player, Island island, List<Order> activeOrders, 
                                     long totalPlayTime, String saveName) {
        ensureSaveDirectoryExists();
        
        GameSave gameSave = new GameSave(player, island, activeOrders, totalPlayTime, saveName);
        String fileName = SAVE_DIR + File.separator + saveName + SAVE_EXTENSION;
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(gameSave);
            updateSaveInfo(saveName);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static GameSave loadGame(String saveName) {
        String fileName = SAVE_DIR + File.separator + saveName + SAVE_EXTENSION;
        File saveFile = new File(fileName);
        
        if (!saveFile.exists()) {
            return null;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(saveFile))) {
            return (GameSave) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static List<String> listSaveFiles() {
        List<String> saveFiles = new ArrayList<>();
        File saveDir = new File(SAVE_DIR);
        
        if (!saveDir.exists() || !saveDir.isDirectory()) {
            return saveFiles;
        }
        
        File[] files = saveDir.listFiles((dir, name) -> name.endsWith(SAVE_EXTENSION));
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                saveFiles.add(name.substring(0, name.length() - SAVE_EXTENSION.length()));
            }
        }
        
        return saveFiles;
    }

    public static boolean deleteSave(String saveName) {
        String fileName = SAVE_DIR + File.separator + saveName + SAVE_EXTENSION;
        File saveFile = new File(fileName);
        
        if (saveFile.exists()) {
            return saveFile.delete();
        }
        return false;
    }

    public static boolean saveExists(String saveName) {
        String fileName = SAVE_DIR + File.separator + saveName + SAVE_EXTENSION;
        return new File(fileName).exists();
    }

    private static void ensureSaveDirectoryExists() {
        File saveDir = new File(SAVE_DIR);
        if (!saveDir.exists()) {
            saveDir.mkdirs();
        }
    }

    private static void updateSaveInfo(String saveName) {
        // 可以在这里实现更详细的存档信息管理
    }
}
