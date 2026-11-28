package com.example.Miaudote.animal.repository;

import com.example.Miaudote.animal.model.AnimalImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AnimalImageRepository extends JpaRepository<AnimalImage, UUID> {

    List<AnimalImage> findAllByAnimal_Id(UUID animalId);
}