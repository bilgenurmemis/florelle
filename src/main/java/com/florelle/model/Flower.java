package com.florelle.model;

public class Flower {

    private int id;
    private String name;
    private int seedPrice;
    private int sellPrice;
    private int growthTime;

    private Rarity rarity;
    private int requiredLevel;
    private int xpReward;

    public Flower(int id, String name, int seedPrice,
                  int sellPrice, int growthTime,
                  Rarity rarity, int requiredLevel,
                  int xpReward) {

        this.id = id;
        this.name = name;
        this.seedPrice = seedPrice;
        this.sellPrice = sellPrice;
        this.growthTime = growthTime;
        this.rarity = rarity;
        this.requiredLevel = requiredLevel;
        this.xpReward = xpReward;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getSeedPrice() {
        return seedPrice;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public int getGrowthTime() {
        return growthTime;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public int getRequiredLevel() {
        return requiredLevel;
    }

    public int getXpReward() {
        return xpReward;
    }
}