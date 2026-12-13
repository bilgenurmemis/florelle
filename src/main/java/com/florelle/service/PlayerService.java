package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.model.Player;
import com.florelle.repository.PlayerRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;

import java.nio.charset.StandardCharsets;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final FlowerService flowerService;
    private final PasswordEncoder passwordEncoder;

    public PlayerService(FlowerService flowerService,
                         PlayerRepository playerRepository,
                         PasswordEncoder passwordEncoder) {

        this.flowerService = flowerService;
        this.playerRepository = playerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String password) {

        if (username == null ||
                !username.matches("[a-z0-9_]{3,30}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid username"
            );
        }

        if (password == null || password.length() < 12 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid password length"
            );
        }

        if (playerRepository.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        String passwordHash = passwordEncoder.encode(password);

        Player player = new Player(username, passwordHash);

        try {
            playerRepository.saveAndFlush(player);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }
    }

    public Player getPlayer(String username) {

        Player player = playerRepository.findForUpdate(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Player not found"
                ));

        // Load collections before the transaction ends.
        player.getSeeds();
        player.getHarvestedFlowers();
        player.getFlowerCollection().getDiscoveredFlowerIds();

        return player;
    }

    public Player buySeed(String username, int flowerId) {

        Player player = getPlayer(username);
        Flower flower = flowerService.getFlowerById(flowerId);

        checkRequiredLevel(player, flower);

        if (!player.spendCoins(flower.getSeedPrice())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough coins"
            );
        }

        player.addSeed(flowerId);

        return player;
    }

    public void useSeed(String username, int flowerId) {

        Player player = getPlayer(username);
        Flower flower = flowerService.getFlowerById(flowerId);

        checkRequiredLevel(player, flower);

        if (!player.removeSeed(flowerId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough seeds"
            );
        }
    }

    public void collectFlower(String username, int flowerId) {

        Player player = getPlayer(username);
        Flower flower = flowerService.getFlowerById(flowerId);

        player.addHarvestedFlower(flowerId);
        player.addXp(flower.getXpReward());

        player.getFlowerCollection()
                .discoverFlower(flowerId);
    }

    public Player upgradeGarden(String username) {

        Player player = getPlayer(username);

        if (player.getGardenCapacity() >= Player.MAX_GARDEN_CAPACITY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Garden is at maximum capacity"
            );
        }

        int cost = player.getGardenUpgradeCost();

        if (!player.spendCoins(cost)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Not enough coins to upgrade garden"
            );
        }

        player.expandGarden();

        return player;
    }

    public Player sellFlower(String username, int flowerId) {

        Player player = getPlayer(username);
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

    private void checkRequiredLevel(Player player, Flower flower) {

        if (player.getLevel() < flower.getRequiredLevel()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Required level: " + flower.getRequiredLevel()
            );
        }
    }
}