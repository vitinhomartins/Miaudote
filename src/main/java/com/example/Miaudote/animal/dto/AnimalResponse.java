package com.example.Miaudote.animal.dto;

import com.example.Miaudote.animal.model.Animal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record AnimalResponse(
        UUID id,
        String name,
        String species,
        String breed,
        String sex,
        String size,
        LocalDate birthDate,
        String description,
        Boolean vaccinated,
        Boolean neutered,
        String city,
        String state,
        String status,
        UUID createdById,
        String createdByName,
        LocalDateTime createdAt
) {

    public static AnimalResponse from(Animal animal) {
        return new AnimalResponse(
                animal.getId(),
                animal.getName(),
                animal.getSpecies().name(),
                animal.getBreed(),
                animal.getSex().name(),
                animal.getSize().name(),
                animal.getBirthDate(),
                animal.getDescription(),
                animal.getVaccinated(),
                animal.getNeutered(),
                animal.getCity(),
                animal.getState(),
                animal.getStatus().name(),
                animal.getCreatedBy().getId(),
                animal.getCreatedBy().getName(),
                animal.getCreatedAt()
        );
    }
}