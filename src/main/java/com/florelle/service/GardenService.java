package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.model.GardenPlant;
import com.florelle.model.Player;
import com.florelle.repository.GardenPlantRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Comparator;

@Service
@Transactional
public class GardenService {

    private static final int NEIGHBOR_SEED_GIFT = 3;

    private final FlowerService flowerService;
    private final PlayerService playerService;
    private final GardenPlantRepository gardenPlantRepository;

    public GardenService(
            FlowerService flowerService,
            PlayerService playerService,
            GardenPlantRepository gardenPlantRepository) {

        this.flowerService = flowerService;
        this.playerService = playerService;
        this.gardenPlantRepository = gardenPlantRepository;
    }

    public List<GardenPlant> getGarden(String username) {

        Player player = playerService.getPlayer(username);

        List<GardenPlant> garden =
                gardenPlantRepository.findAllByPlayer_Id(
                        player.getId()
                );

        assignMissingSlots(garden, player.getGardenCapacity());

        return garden;
    }

    public GardenPlant plantFlower(
            String username, int flowerId, Integer slotIndex) {

        Player player = playerService.getPlayer(username);

        List<GardenPlant> garden = gardenPlantRepository.findAllByPlayer_Id(player.getId());
        long plantCount = garden.size();
        int openSlots = Math.min(player.getGardenCapacity(), Player.MAX_GARDEN_CAPACITY);

        if (plantCount >= openSlots) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Garden is full"
            );
        }

        Set<Integer> occupied = assignMissingSlots(garden, player.getGardenCapacity());
        if (slotIndex == null) {
            slotIndex = firstFreeSlot(occupied, openSlots);
        }
        if (slotIndex < 1 || slotIndex > openSlots || occupied.contains(slotIndex)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or occupied slot");
        }

        Flower flower = flowerService.getFlowerById(flowerId);

        playerService.useSeed(username, flowerId);

        GardenPlant plant = new GardenPlant(player, flower);

        plant.setSlotIndex(slotIndex);
        return gardenPlantRepository.save(plant);
    }

    public GardenPlant getPlantById(
            String username, int plantId) {

        Player player = playerService.getPlayer(username);

        GardenPlant plant = gardenPlantRepository
                .findByIdAndPlayer_Id(
                        plantId, player.getId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Plant not found"
                ));

        return plant;
    }

    public GardenPlant waterPlant(
            String username, int plantId) {

        GardenPlant plant = getPlantById(username, plantId);

        if (!plant.water(Instant.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This plant is not thirsty right now"
            );
        }

        return plant;
    }

    public GardenPlant harvestPlant(
            String username, int plantId) {

        GardenPlant plant = getPlantById(username, plantId);

        if (!plant.isReadyToHarvest()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Flower is not ready to harvest"
            );
        }

        playerService.collectFlower(
                username, plant.getFlowerId()
        );

        gardenPlantRepository.delete(plant);

        return plant;
    }

    /**
     * A player with no coins, seeds, plants or flowers to sell could never
     * play again. In that case a kind neighbor gives them a few cheap seeds.
     */
    public Player claimNeighborSeeds(String username) {

        Player player = playerService.getPlayer(username);

        Flower cheapest = flowerService.getAllFlowers().stream()
                .filter(f -> f.getRequiredLevel() <= player.getLevel())
                .min(Comparator.comparingInt(Flower::getSeedPrice))
                .orElseThrow();

        boolean hasSeeds = player.getSeeds().values().stream().anyMatch(n -> n > 0);
        boolean hasFlowers = player.getHarvestedFlowers().values().stream().anyMatch(n -> n > 0);
        boolean hasPlants = gardenPlantRepository.countByPlayer_Id(player.getId()) > 0;
        boolean canBuy = player.getCoins() >= cheapest.getSeedPrice();

        if (hasSeeds || hasFlowers || hasPlants || canBuy) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You can still keep your garden going on your own"
            );
        }

        for (int i = 0; i < NEIGHBOR_SEED_GIFT; i++) {
            player.addSeed(cheapest.getId());
        }

        return player;
    }

    /** Removes a plant without a harvest. The seed is lost. */
    public void digUpPlant(String username, int plantId) {

        GardenPlant plant = getPlantById(username, plantId);

        gardenPlantRepository.delete(plant);
    }

    // Existing plants are assigned a stable slot without deleting saved data.
    private Set<Integer> assignMissingSlots(List<GardenPlant> garden, int capacity) {
        Set<Integer> occupied = new HashSet<>();
        garden.sort(Comparator.comparingInt(GardenPlant::getId));
        for (GardenPlant plant : garden) {
            if (plant.getSlotIndex() != null) {
                occupied.add(plant.getSlotIndex());
            }
        }
        for (GardenPlant plant : garden) {
            if (plant.getSlotIndex() == null) {
                int slot = firstFreeSlot(occupied, capacity);
                if (slot == -1) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "No slot available for saved plant");
                }
                plant.setSlotIndex(slot);
                occupied.add(slot);
            }
        }
        return occupied;
    }

    private int firstFreeSlot(Set<Integer> occupied, int capacity) {
        for (int i = 1; i <= capacity; i++) {
            if (!occupied.contains(i)) return i;
        }
        return -1;
    }
}