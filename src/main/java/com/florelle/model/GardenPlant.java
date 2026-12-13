package com.florelle.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Duration;
import java.time.Instant;

/**
 * A flower planted in one of the player's garden plots.
 *
 * Growing works in two phases:
 *   seed   --water--> sprout (growing) --> sprout (thirsty)
 *          --water--> bud (growing)    --> bloom (ready to harvest)
 *
 * Each phase takes half of the flower's growth time.
 */
@Entity
@Table(name = "garden_plants")
public class GardenPlant {

    public static final int WATERINGS_NEEDED = 2;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "flower_id", nullable = false)
    private Flower flower;

    // Nullable so existing plants can be assigned a slot on first load.
    private Integer slotIndex;

    private Instant plantedAt;

    /** Time of the most recent watering. */
    private Instant wateredAt;

    // Nullable because plants saved before this column existed have no value.
    private Integer waterCount;

    protected GardenPlant() {
    }

    public GardenPlant(Player player, Flower flower) {
        this.player = player;
        this.flower = flower;
        this.plantedAt = Instant.now();
        this.waterCount = 0;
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
        return flower.getId();
    }

    public Flower getFlower() {
        return flower;
    }

    public Instant getPlantedAt() {
        return plantedAt;
    }

    public Instant getWateredAt() {
        return wateredAt;
    }

    public int getWaterCount() {
        if (waterCount == null) {
            // Old saves only had one watering, which finished the plant.
            return wateredAt == null ? 0 : WATERINGS_NEEDED;
        }
        return waterCount;
    }

    // ---- growth, calculated from the saved timestamps ----

    public GrowthStage getStage() {
        return stageAt(Instant.now());
    }

    public boolean isThirsty() {
        return isThirstyAt(Instant.now());
    }

    public boolean isReadyToHarvest() {
        return isReadyAt(Instant.now());
    }

    /** Seconds until the current growing phase ends, 0 when not growing. */
    public long getSecondsLeft() {
        return secondsLeftAt(Instant.now());
    }

    public GrowthStage stageAt(Instant now) {
        return switch (getWaterCount()) {
            case 0 -> GrowthStage.SEED;
            case 1 -> GrowthStage.SPROUT;
            default -> phaseFinished(now) ? GrowthStage.BLOOM : GrowthStage.BUD;
        };
    }

    public boolean isThirstyAt(Instant now) {
        int count = getWaterCount();
        return count == 0 || (count < WATERINGS_NEEDED && phaseFinished(now));
    }

    public boolean isReadyAt(Instant now) {
        return getWaterCount() >= WATERINGS_NEEDED && phaseFinished(now);
    }

    public long secondsLeftAt(Instant now) {
        if (wateredAt == null) {
            return 0;
        }
        long left = Duration.between(now, phaseEnd()).toSeconds();
        return Math.max(0, left);
    }

    /**
     * Waters the plant if it needs water.
     *
     * @return false when the plant was not thirsty
     */
    public boolean water(Instant now) {
        if (!isThirstyAt(now)) {
            return false;
        }
        waterCount = getWaterCount() + 1;
        wateredAt = now;
        return true;
    }

    private boolean phaseFinished(Instant now) {
        return wateredAt != null && !now.isBefore(phaseEnd());
    }

    private Instant phaseEnd() {
        long phaseSeconds = Math.max(1, flower.getGrowthTime() / WATERINGS_NEEDED);
        return wateredAt.plusSeconds(phaseSeconds);
    }
}
