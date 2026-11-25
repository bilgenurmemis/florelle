package com.florelle.model;

import java.util.HashMap;
import java.util.Map;

public class Player {

    private int id;
    private String username;
    private int coins;
    private int xp = 0;
    private int gardenCapacity = 6;
    private final FlowerCollection flowerCollection =
            new FlowerCollection();

    private final Map<Integer, Integer> seeds = new HashMap<>();
    private final Map<Integer, Integer> harvestedFlowers = new HashMap<>();

    public Player(int id, String username) {
        this.id = id;
        this.username = username;
        this.coins = 100;

        seeds.put(1, 3);
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getCoins() {
        return coins;
    }

    public Map<Integer, Integer> getSeeds() {
        return Map.copyOf(seeds);
    }

    public Map<Integer, Integer> getHarvestedFlowers() {
        return Map.copyOf(harvestedFlowers);
    }

    public void addCoins(int amount) {
        coins += amount;
    }

    public boolean spendCoins(int amount) {
        if (coins < amount) {
            return false;
        }

        coins -= amount;
        return true;
    }

    public void addSeed(int flowerId) {
        seeds.put(flowerId,
                seeds.getOrDefault(flowerId, 0) + 1);
    }

    public boolean removeSeed(int flowerId) {
        int amount = seeds.getOrDefault(flowerId, 0);

        if (amount == 0) {
            return false;
        }

        seeds.put(flowerId, amount - 1);
        return true;
    }

    public void addHarvestedFlower(int flowerId) {
        harvestedFlowers.put(flowerId,
                harvestedFlowers.getOrDefault(flowerId, 0) + 1);
    }

    public boolean removeHarvestedFlower(int flowerId) {
        int amount = harvestedFlowers.getOrDefault(flowerId, 0);

        if (amount == 0) {
            return false;
        }

        harvestedFlowers.put(flowerId, amount - 1);
        return true;
    }
    public int getXp() {
        return xp;
    }

    public int getLevel() {
        return 1 + xp / 100;
    }

    public int getXpToNextLevel() {
        return 100 - (xp % 100);
    }

    public void addXp(int amount) {
        xp += amount;
    }

    public int getGardenCapacity() {
        return gardenCapacity;
    }

    public int getGardenUpgradeCost() {
        return 50 + ((gardenCapacity - 6) / 2) * 25;
    }

    public void expandGarden() {
        gardenCapacity += 2;
    }
    public FlowerCollection getFlowerCollection() {
        return flowerCollection;
    }
}