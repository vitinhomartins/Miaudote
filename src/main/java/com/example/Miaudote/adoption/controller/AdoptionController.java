
package com.example.Miaudote.adoption.controller;

import com.example.Miaudote.adoption.dto.AdoptionDecisionDto;
import com.example.Miaudote.adoption.dto.AdoptionRequestDto;
import com.example.Miaudote.adoption.dto.AdoptionResponse;
import com.example.Miaudote.adoption.service.AdoptionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/adoptions")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    // Criar uma solicitação de adoção
    @PostMapping
    public AdoptionResponse create(
            @RequestBody @Valid AdoptionRequestDto request,
            Authentication authentication
    ) {
        return adoptionService.create(
                request,
                authentication.getName()
        );
    }

    @PatchMapping("/{id}/cancel")
    public AdoptionResponse cancel(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        return adoptionService.cancel(
                id,
                authentication.getName()
        );
    }


    @PatchMapping("/{id}/complete")
    public AdoptionResponse complete(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        return adoptionService.complete(
                id,
                authentication.getName(),
                isAdmin
        );
    }


    @PatchMapping("/{id}/decision")
    public AdoptionResponse decide(
            @PathVariable UUID id,
            @RequestBody @Valid AdoptionDecisionDto decision,
            Authentication authentication
    ) {
        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        return adoptionService.decide(
                id,
                decision.status(),
                authentication.getName(),
                isAdmin
        );
    }

    // Listar minhas solicitações
    @GetMapping("/my-requests")
    public Page<AdoptionResponse> findMyRequests(
            Authentication authentication,
            Pageable pageable
    ) {
        return adoptionService.findMyRequests(
                authentication.getName(),
                pageable
        );
    }

    // Listar solicitações recebidas para um animal
    @GetMapping("/animals/{animalId}")
    public Page<AdoptionResponse> findReceivedRequests(
            @PathVariable UUID animalId,
            Authentication authentication,
            Pageable pageable
    ) {
        return adoptionService.findReceivedRequests(
                animalId,
                authentication.getName(),
                pageable
        );
    }
}
