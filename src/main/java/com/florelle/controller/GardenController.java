package com.florelle.controller;

import com.florelle.model.GardenPlant;
import com.florelle.service.GardenService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/garden")
public class GardenController {

    private final GardenService gardenService;

    public GardenController(GardenService gardenService) {
        this.gardenService = gardenService;
    }

    @GetMapping
    public List<GardenPlant> getGarden() {
        return gardenService.getGarden();
    }

    @PostMapping("/plant/{flowerId}")
    public GardenPlant plantFlower(@PathVariable int flowerId) {
        return gardenService.plantFlower(flowerId);
    }
    @PostMapping("/water/{plantId}")
    public GardenPlant waterPlant(@PathVariable int plantId) {
        return gardenService.waterPlant(plantId);
    }
    @PostMapping("/harvest/{plantId}")
    public GardenPlant harvestPlant(@PathVariable int plantId) {
        return gardenService.harvestPlant(plantId);
    }
}