package com.example.Miaudote.animal.dto;

import com.example.Miaudote.animal.model.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AnimalRequest(

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        AnimalSpecies species,

        @Size(max = 100)
        String breed,

        @NotNull
        AnimalSex sex,

        @NotNull
        AnimalSize size,

        @Past
        LocalDate birthDate,

        @NotBlank
        @Size(max = 2000)
        String description,

        Boolean vaccinated,

        Boolean neutered,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Pattern(regexp = "[A-Za-z]{2}")
        String state

) {}