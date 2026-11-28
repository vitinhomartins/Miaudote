package com.example.Miaudote.adoption.dto;

import com.example.Miaudote.adoption.model.AdoptionRequest;
import com.example.Miaudote.adoption.model.AdoptionStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record AdoptionResponse(
        UUID id,
        UUID animalId,
        String animalName,
        UUID requesterId,
        String requesterName,
        AdoptionStatus status,
        LocalDateTime createdAt
) {

    public static AdoptionResponse from(AdoptionRequest request) {

        return new AdoptionResponse(
                request.getId(),
                request.getAnimal().getId(),
                request.getAnimal().getName(),
                request.getRequester().getId(),
                request.getRequester().getName(),
                request.getStatus(),
                request.getCreatedAt()
        );
    }
}