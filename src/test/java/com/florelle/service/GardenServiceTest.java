package com.florelle.service;

import com.florelle.model.GardenPlant;
import com.florelle.model.GrowthStage;
import com.florelle.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class GardenServiceTest {

    private static final String USER = "test_gardener";

    @Autowired
    private PlayerService playerService;

    @Autowired
    private GardenService gardenService;

    @Autowired
    private FlowerService flowerService;

    @BeforeEach
    void createPlayer() {
        playerService.register(USER, "a-long-test-password");
    }

    @Test
    void catalogIsLoadedFromDataSql() {
        assertEquals(17, flowerService.getAllFlowers().size());
        assertEquals("Tulip", flowerService.getFlowerById(1).getName());
    }

    @Test
    void plantingUsesASeedAndTakesTheChosenSlot() {
        GardenPlant plant = gardenService.plantFlower(USER, 1, 4);

        assertEquals(4, plant.getSlotIndex());
        assertEquals(GrowthStage.SEED, plant.getStage());
        assertEquals(2, playerService.getPlayer(USER).getSeeds().get(1));
    }

    @Test
    void cannotPlantTwiceInTheSameSlot() {
        gardenService.plantFlower(USER, 1, 2);

        assertThrows(ResponseStatusException.class,
                () -> gardenService.plantFlower(USER, 1, 2));
    }

    @Test
    void cannotPlantInALockedSlot() {
        assertThrows(ResponseStatusException.class,
                () -> gardenService.plantFlower(USER, 1, Player.MAX_GARDEN_CAPACITY));
    }

    @Test
    void cannotHarvestBeforeTheFlowerBlooms() {
        GardenPlant plant = gardenService.plantFlower(USER, 1, 1);
        gardenService.waterPlant(USER, plant.getId());

        assertThrows(ResponseStatusException.class,
                () -> gardenService.harvestPlant(USER, plant.getId()));
    }

    @Test
    void digUpRemovesThePlant() {
        GardenPlant plant = gardenService.plantFlower(USER, 1, 1);
        gardenService.digUpPlant(USER, plant.getId());

        assertTrue(gardenService.getGarden(USER).isEmpty());
    }

    @Test
    void neighborHelpsAPlayerWhoIsStuck() {
        // Plant all three starting seeds, dig them up and spend every coin
        for (int slot = 1; slot <= 3; slot++) {
            GardenPlant plant = gardenService.plantFlower(USER, 1, slot);
            gardenService.digUpPlant(USER, plant.getId());
        }
        playerService.getPlayer(USER).spendCoins(100);

        Player player = gardenService.claimNeighborSeeds(USER);

        assertEquals(3, player.getSeeds().get(5)); // Daisy is the cheapest seed
    }

    @Test
    void neighborDoesNotHelpWhenThePlayerCanStillPlay() {
        assertThrows(ResponseStatusException.class,
                () -> gardenService.claimNeighborSeeds(USER));
    }
}
