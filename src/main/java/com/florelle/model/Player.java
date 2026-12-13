package com.florelle.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Entity
@Table(name = "players")
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false, unique = true, length = 30)
    private String username;

    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    private int coins = 100;
    private int xp = 0;
    public static final int MAX_GARDEN_CAPACITY = 12;
    private int gardenCapacity = 6;

    @ElementCollection
    @CollectionTable(
            name = "player_discovered_flowers",
            joinColumns = @JoinColumn(name = "player_id")
    )
    @Column(name = "flower_id")
    private Set<Integer> discoveredFlowerIds = new HashSet<>();

    @ElementCollection
    @CollectionTable(
            name = "player_seeds",
            joinColumns = @JoinColumn(name = "player_id")
    )
    @MapKeyColumn(name = "flower_id")
    @Column(name = "amount")
    private Map<Integer, Integer> seeds = new HashMap<>();

    @ElementCollection
    @CollectionTable(
            name = "player_harvested_flowers",
            joinColumns = @JoinColumn(name = "player_id")
    )
    @MapKeyColumn(name = "flower_id")
    @Column(name = "amount")
    private Map<Integer, Integer> harvestedFlowers = new HashMap<>();

    protected Player() {
    }

    public Player(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;

        seeds.put(1, 3);
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    @JsonIgnore
    public String getPasswordHash() {
        return passwordHash;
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
        if (gardenCapacity < MAX_GARDEN_CAPACITY) {
            gardenCapacity = Math.min(gardenCapacity + 2, MAX_GARDEN_CAPACITY);
        }
    }

    public FlowerCollection getFlowerCollection() {
        return new FlowerCollection(discoveredFlowerIds);
    }
}