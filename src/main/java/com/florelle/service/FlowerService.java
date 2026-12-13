package com.florelle.service;

import com.florelle.model.Flower;
import com.florelle.repository.FlowerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class FlowerService {

    private final FlowerRepository flowerRepository;

    public FlowerService(FlowerRepository flowerRepository) {
        this.flowerRepository = flowerRepository;
    }

    public List<Flower> getAllFlowers() {
        return flowerRepository.findAllByOrderByRequiredLevelAscSeedPriceAsc();
    }

    public Flower getFlowerById(int flowerId) {
        return flowerRepository.findById(flowerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Flower not found"
                ));
    }
}
