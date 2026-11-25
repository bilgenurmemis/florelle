package com.florelle.model;

public class Flower {

    private int id;
    private String name;
    private int seedPrice;
    private int sellPrice;
    private int growthTime;

    public Flower(int id, String name, int seedPrice,
                  int sellPrice, int growthTime) {

        this.id = id;
        this.name = name;
        this.seedPrice = seedPrice;
        this.sellPrice = sellPrice;
        this.growthTime = growthTime;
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
}