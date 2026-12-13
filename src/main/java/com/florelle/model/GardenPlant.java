package com.florelle.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

@Entity
@Table(name = "garden_plants")
public class GardenPlant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @Column(nullable = false)
    private int flowerId;

    // Nullable so existing plants can be assigned a slot on first load.
    private Integer slotIndex;

    @Transient
    private Flower flower;

    private Instant wateredAt;

    protected GardenPlant() {
    }

    public GardenPlant(Player player, Flower flower) {
        this.player = player;
        this.flower = flower;
        this.flowerId = flower.getId();
    }

    public Integer getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public int getId() {
        return id;
    }

    public int getFlowerId() {
        return flowerId;
    }

    public Flower getFlower() {
        return flower;
    }

    public void setFlower(Flower flower) {
        this.flower = flower;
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

        return !Instant.now().isBefore(
                wateredAt.plusSeconds(flower.getGrowthTime())
        );
    }
}