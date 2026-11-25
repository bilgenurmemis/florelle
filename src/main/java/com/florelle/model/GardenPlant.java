package com.florelle.model;

import java.time.Instant;

public class GardenPlant {

    private int id;
    private Flower flower;
    private Instant wateredAt;

    public GardenPlant(int id, Flower flower) {
        this.id = id;
        this.flower = flower;
        this.wateredAt = null;
    }

    public int getId() {
        return id;
    }

    public Flower getFlower() {
        return flower;
    }

    public Instant getWateredAt() {
        return wateredAt;
    }

    public boolean isWatered() {
        return wateredAt != null;
    }

    public void water() {
        if (!isWatered()) {
            wateredAt = Instant.now();
        }
    }

    public boolean isReadyToHarvest() {

        if (!isWatered()) {
            return false;
        }

        Instant readyTime =
                wateredAt.plusSeconds(flower.getGrowthTime());

        return !Instant.now().isBefore(readyTime);
    }
}