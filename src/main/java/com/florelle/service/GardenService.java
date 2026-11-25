package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.model.GardenPlant;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

@Service
public class GardenService {

    private final List<GardenPlant> plants = new ArrayList<>();

    private final FlowerService flowerService;
    private final PlayerService playerService;

    private int nextId = 1;

    public GardenService(FlowerService flowerService,
                         PlayerService playerService) {

        this.flowerService = flowerService;
        this.playerService = playerService;
    }

    public List<GardenPlant> getGarden() {
        return plants;
    }

    public GardenPlant plantFlower(int flowerId) {

        Flower flower = flowerService.getFlowerById(flowerId);

        int capacity = playerService.getPlayer()
                .getGardenCapacity();

        if (plants.size() >= capacity) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Garden is full"
            );
        }

        playerService.useSeed(flowerId);

        GardenPlant plant = new GardenPlant(nextId, flower);

        nextId++;
        plants.add(plant);

        return plant;
    }

    public GardenPlant getPlantById(int plantId) {

        for (GardenPlant plant : plants) {

            if (plant.getId() == plantId) {
                return plant;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Plant not found"
        );
    }

    public GardenPlant waterPlant(int plantId) {

        GardenPlant plant = getPlantById(plantId);

        plant.water();

        return plant;
    }

    public GardenPlant harvestPlant(int plantId) {

        GardenPlant plant = getPlantById(plantId);

        if (!plant.isReadyToHarvest()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Plant is not ready to harvest"
            );
        }

        playerService.collectFlower(
                plant.getFlower().getId()
        );

        plants.remove(plant);

        return plant;
    }
}