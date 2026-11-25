package com.florelle.controller;

import com.florelle.model.Player;
import com.florelle.service.PlayerService;
import org.springframework.web.bind.annotation.*;
import com.florelle.model.FlowerCollection;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public Player getPlayer() {
        return playerService.getPlayer();
    }

    @PostMapping("/buy/{flowerId}")
    public Player buySeed(@PathVariable int flowerId) {
        return playerService.buySeed(flowerId);
    }

    @PostMapping("/sell/{flowerId}")
    public Player sellFlower(@PathVariable int flowerId) {
        return playerService.sellFlower(flowerId);
    }
    @PostMapping("/upgrade-garden")
    public Player upgradeGarden() {
        return playerService.upgradeGarden();
    }
    @GetMapping("/collection")
    public FlowerCollection getCollection() {
        return playerService.getPlayer()
                .getFlowerCollection();
    }
}