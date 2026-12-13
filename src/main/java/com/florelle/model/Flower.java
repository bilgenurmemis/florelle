package com.florelle.model;

import jakarta.persistence.*;

/**
 * A flower type from the catalog. The catalog lives in the "flowers" table
 * and is filled from data.sql when the application starts.
 */
@Entity
@Table(name = "flowers")
public class Flower {

    @Id
    private int id;

    @Column(nullable = false, unique = true, length = 40)
    private String name;

    private int seedPrice;
    private int sellPrice;

    /** Total growing time in seconds (both growing phases together). */
    private int growthTime;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Rarity rarity;

    private int requiredLevel;
    private int xpReward;

    // Used by the frontend to draw the flower.
    @Column(length = 20)
    private String shape;

    @Column(length = 7)
    private String petalColor;

    @Column(length = 7)
    private String centerColor;

    @Column(length = 160)
    private String description;

    protected Flower() {
    }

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

    public String getShape() {
        return shape;
    }

    public String getPetalColor() {
        return petalColor;
    }

    public String getCenterColor() {
        return centerColor;
    }

    public String getDescription() {
        return description;
    }
}
