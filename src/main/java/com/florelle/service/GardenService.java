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
    private int nextId = 1;

    public GardenService(FlowerService flowerService) {
        this.flowerService = flowerService;
    }

    public List<GardenPlant> getGarden() {
        return plants;
    }

    public GardenPlant plantFlower(int flowerId) {

        for (Flower flower : flowerService.getAllFlowers()) {

            if (flower.getId() == flowerId) {

                GardenPlant plant =
                        new GardenPlant(nextId, flower);

                nextId++;
                plants.add(plant);

                return plant;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Flower not found"
        );
    }
}