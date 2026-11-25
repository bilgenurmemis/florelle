package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.model.Player;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PlayerService {

    private final Player player = new Player(1, "Gardener");
    private final FlowerService flowerService;

    public PlayerService(FlowerService flowerService) {
        this.flowerService = flowerService;
    }

    public Player getPlayer() {
        return player;
    }

    public Player buySeed(int flowerId) {

        Flower flower = flowerService.getFlowerById(flowerId);

        if (!player.spendCoins(flower.getSeedPrice())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough coins"
            );
        }

        player.addSeed(flowerId);

        return player;
    }

    public void useSeed(int flowerId) {

        if (!player.removeSeed(flowerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough seeds"
            );
        }
    }

    public void collectFlower(int flowerId) {
        player.addHarvestedFlower(flowerId);
    }

    public Player sellFlower(int flowerId) {

        Flower flower = flowerService.getFlowerById(flowerId);

        if (!player.removeHarvestedFlower(flowerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No harvested flowers to sell"
            );
        }

        player.addCoins(flower.getSellPrice());

        return player;
    }
}