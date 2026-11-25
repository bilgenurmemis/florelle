package com.florelle.service;

import com.florelle.model.Flower;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FlowerService {

    private final List<Flower> flowers = List.of(
            new Flower(1, "Tulip", 10, 25, 30),
            new Flower(2, "Lilium", 25, 60, 60),
            new Flower(3, "Mimosa", 15, 35, 45),
            new Flower(4, "Higanbana", 50, 120, 120)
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