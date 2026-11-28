package com.example.Miaudote.adoption.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AdoptionRequestDto(

        @NotNull
        UUID animalId

) {
}