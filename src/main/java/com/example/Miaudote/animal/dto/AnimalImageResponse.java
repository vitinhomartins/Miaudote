package com.example.Miaudote.animal.dto;

import com.example.Miaudote.animal.model.AnimalImage;

import java.time.LocalDateTime;
import java.util.UUID;

public record AnimalImageResponse(
        UUID id,
        UUID animalId,
        String imageUrl,
        LocalDateTime createdAt
) {
    public static AnimalImageResponse from(AnimalImage image) {
        return new AnimalImageResponse(
                image.getId(),
                image.getAnimal().getId(),
                image.getImageUrl(),
                image.getCreatedAt()
        );
    }
}