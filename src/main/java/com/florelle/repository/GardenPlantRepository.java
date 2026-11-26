package com.florelle.repository;

import com.florelle.model.GardenPlant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GardenPlantRepository
        extends JpaRepository<GardenPlant, Integer> {

    List<GardenPlant> findAllByPlayer_Id(int playerId);

    Optional<GardenPlant> findByIdAndPlayer_Id(
            int id, int playerId
    );

    long countByPlayer_Id(int playerId);
}