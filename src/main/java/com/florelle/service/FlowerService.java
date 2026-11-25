package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.model.Rarity;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FlowerService {

    private final List<Flower> flowers = List.of(

            new Flower(1, "Tulip", 10, 25, 30,
                    Rarity.COMMON, 1, 25),

            new Flower(2, "Lilium", 25, 60, 60,
                    Rarity.UNCOMMON, 1, 35),

            new Flower(3, "Mimosa", 15, 35, 45,
                    Rarity.UNCOMMON, 1, 30),

            new Flower(4, "Higanbana", 50, 120, 120,
                    Rarity.RARE, 3, 60),

            new Flower(5, "Daisy", 8, 18, 20,
                    Rarity.COMMON, 1, 15),

            new Flower(6, "Lavender", 35, 85, 90,
                    Rarity.UNCOMMON, 2, 45),

            new Flower(7, "Orchid", 100, 250, 180,
                    Rarity.EPIC, 4, 100),

            new Flower(8, "Queen of the Night", 200, 550, 300,
                    Rarity.LEGENDARY, 5, 150)
    );

    public List<Flower> getAllFlowers() {
        return flowers;
    }

    public Flower getFlowerById(int flowerId) {

        for (Flower flower : flowers) {
            if (flower.getId() == flowerId) {
                return flower;
            }
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Flower not found"
        );
    }
}