package com.example.Miaudote.animal.repository;

import com.example.Miaudote.animal.model.Animal;
import com.example.Miaudote.animal.model.AnimalStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AnimalRepository extends JpaRepository<Animal, UUID> {

    Page<Animal> findAllByStatus(
            AnimalStatus status,
            Pageable pageable
    );

    boolean existsByIdAndCreatedByEmail(UUID id, String email);
}