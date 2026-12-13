package com.florelle.repository;

import com.florelle.model.Flower;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlowerRepository
        extends JpaRepository<Flower, Integer> {

    List<Flower> findAllByOrderByRequiredLevelAscSeedPriceAsc();
}
