package com.example.Miaudote.animal.controller;

import com.example.Miaudote.animal.dto.AnimalRequest;
import com.example.Miaudote.animal.dto.AnimalResponse;
import com.example.Miaudote.animal.service.AnimalService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    // Listar animais disponíveis
    @GetMapping
    public Page<AnimalResponse> findAvailable(
            @PageableDefault(
                    size = 12,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return animalService.findAvailable(pageable);
    }

    // Buscar animal específico
    @GetMapping("/{id}")
    public AnimalResponse findById(@PathVariable UUID id) {
        return animalService.findById(id);
    }

    // Cadastrar animal
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnimalResponse create(
            @Valid @RequestBody AnimalRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return animalService.create(
                request,
                jwt.getSubject()
        );
    }

    // Atualizar animal
    @PutMapping("/{id}")
    public AnimalResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody AnimalRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        boolean isAdmin = jwt.getClaimAsStringList("roles")
                .contains("ADMIN");

        return animalService.update(
                id,
                request,
                jwt.getSubject(),
                isAdmin
        );
    }

    // Desativar animal
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt
    ) {
        boolean isAdmin = jwt.getClaimAsStringList("roles")
                .contains("ADMIN");

        animalService.deactivate(
                id,
                jwt.getSubject(),
                isAdmin
        );
    }
}