package com.florelle.model;

public class GardenPlant {

    private int id;
    private Flower flower;
    private boolean watered;

    public GardenPlant(int id, Flower flower) {
        this.id = id;
        this.flower = flower;
        this.watered = false;
    }

    public int getId() {
        return id;
    }

    public Flower getFlower() {
        return flower;
    }

    public boolean isWatered() {
        return watered;
    }

    public void setWatered(boolean watered) {
        this.watered = watered;
    }
}