
package com.example.Miaudote.adoption.dto;

import com.example.Miaudote.adoption.model.AdoptionStatus;
import jakarta.validation.constraints.NotNull;

public record AdoptionDecisionDto(
        @NotNull AdoptionStatus status
) {}
