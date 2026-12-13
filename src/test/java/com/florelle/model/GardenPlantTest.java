package com.florelle.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class GardenPlantTest {

    // 60 seconds in total, so every growing phase takes 30 seconds.
    private final Flower tulip =
            new Flower(1, "Tulip", 10, 25, 60, Rarity.COMMON, 1, 25);

    private final Instant start = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void newPlantIsAThirstySeed() {
        GardenPlant plant = new GardenPlant(null, tulip);

        assertEquals(GrowthStage.SEED, plant.stageAt(start));
        assertTrue(plant.isThirstyAt(start));
        assertFalse(plant.isReadyAt(start));
    }

    @Test
    void firstWateringStartsTheSproutPhase() {
        GardenPlant plant = new GardenPlant(null, tulip);
        plant.water(start);

        Instant later = start.plusSeconds(10);
        assertEquals(GrowthStage.SPROUT, plant.stageAt(later));
        assertFalse(plant.isThirstyAt(later));
        assertEquals(20, plant.secondsLeftAt(later));
    }

    @Test
    void sproutGetsThirstyWhenThePhaseEnds() {
        GardenPlant plant = new GardenPlant(null, tulip);
        plant.water(start);

        Instant later = start.plusSeconds(30);
        assertEquals(GrowthStage.SPROUT, plant.stageAt(later));
        assertTrue(plant.isThirstyAt(later));
    }

    @Test
    void cannotWaterAPlantThatIsStillGrowing() {
        GardenPlant plant = new GardenPlant(null, tulip);
        plant.water(start);

        assertFalse(plant.water(start.plusSeconds(5)));
        assertEquals(1, plant.getWaterCount());
    }

    @Test
    void secondWateringGrowsABudAndThenABloom() {
        GardenPlant plant = new GardenPlant(null, tulip);
        plant.water(start);
        Instant second = start.plusSeconds(30);
        plant.water(second);

        assertEquals(GrowthStage.BUD, plant.stageAt(second.plusSeconds(29)));
        assertFalse(plant.isReadyAt(second.plusSeconds(29)));

        assertEquals(GrowthStage.BLOOM, plant.stageAt(second.plusSeconds(30)));
        assertTrue(plant.isReadyAt(second.plusSeconds(30)));
        assertFalse(plant.isThirstyAt(second.plusSeconds(30)));
    }
}
