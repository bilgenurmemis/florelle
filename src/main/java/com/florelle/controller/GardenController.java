package com.florelle.controller;

import com.florelle.model.GardenPlant;
import com.florelle.model.Player;
import com.florelle.service.GardenService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.security.Principal;

@RestController
@RequestMapping("/api/garden")
public class GardenController {

    private final GardenService gardenService;

    public GardenController(GardenService gardenService) {
        this.gardenService = gardenService;
    }

    @GetMapping
    public List<GardenPlant> getGarden(Principal principal) {

        return gardenService.getGarden(
                principal.getName()
        );
    }

    @PostMapping("/plant/{flowerId}")
    public GardenPlant plantFlower(
            @PathVariable("flowerId") int flowerId,
            @RequestParam(value = "slotIndex", required = false) Integer slotIndex,
            Principal principal) {

        return gardenService.plantFlower(
                principal.getName(), flowerId, slotIndex
        );
    }

    @PostMapping("/water/{plantId}")
    public GardenPlant waterPlant(
            @PathVariable("plantId") int plantId,
            Principal principal) {

        return gardenService.waterPlant(
                principal.getName(), plantId
        );
    }

    @PostMapping("/harvest/{plantId}")
    public GardenPlant harvestPlant(
            @PathVariable("plantId") int plantId,
            Principal principal) {

        return gardenService.harvestPlant(
                principal.getName(), plantId
        );
    }

    @PostMapping("/dig/{plantId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void digUpPlant(
            @PathVariable("plantId") int plantId,
            Principal principal) {

        gardenService.digUpPlant(
                principal.getName(), plantId
        );
    }

    @PostMapping("/neighbor-seeds")
    public Player claimNeighborSeeds(Principal principal) {

        return gardenService.claimNeighborSeeds(
                principal.getName()
        );
    }
}
