package com.florelle.controller;

import com.florelle.model.Player;
import com.florelle.model.FlowerCollection;
import com.florelle.service.PlayerService;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/player")
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    @GetMapping
    public Player getPlayer(Principal principal) {

        return playerService.getPlayer(
                principal.getName()
        );
    }

    @PostMapping("/buy/{flowerId}")
    public Player buySeed(
            @PathVariable("flowerId") int flowerId,
            Principal principal) {

        return playerService.buySeed(
                principal.getName(), flowerId
        );
    }

    @PostMapping("/sell/{flowerId}")
    public Player sellFlower(
            @PathVariable("flowerId") int flowerId,
            Principal principal) {

        return playerService.sellFlower(
                principal.getName(), flowerId
        );
    }

    @PostMapping("/upgrade-garden")
    public Player upgradeGarden(Principal principal) {

        return playerService.upgradeGarden(
                principal.getName()
        );
    }

    @GetMapping("/collection")
    public FlowerCollection getCollection(Principal principal) {

        return playerService.getPlayer(
                principal.getName()
        ).getFlowerCollection();
    }
}