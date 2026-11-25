package com.florelle.controller;

import com.florelle.model.Flower;
import com.florelle.service.FlowerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class FlowerController {

    private final FlowerService flowerService;

    public FlowerController(FlowerService flowerService) {
        this.flowerService = flowerService;
    }

    @GetMapping("/api/flowers")
    public List<Flower> getFlowers() {
        return flowerService.getAllFlowers();
    }
}