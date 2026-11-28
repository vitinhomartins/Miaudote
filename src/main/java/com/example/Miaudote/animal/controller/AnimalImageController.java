
package com.example.Miaudote.animal.controller;

import com.example.Miaudote.animal.dto.AnimalImageResponse;
import com.example.Miaudote.animal.service.AnimalImageService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/animals/{animalId}/images")
public class AnimalImageController {

    private final AnimalImageService imageService;

    public AnimalImageController(AnimalImageService imageService) {
        this.imageService = imageService;
    }

    // Enviar imagem
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public AnimalImageResponse upload(
            @PathVariable UUID animalId,
            @RequestParam("file") MultipartFile file,
            Authentication authentication
    ) {
        String email = authentication.getName();
        boolean isAdmin = isAdmin(authentication);

        return imageService.upload(animalId, file, email, isAdmin);
    }

    // Listar imagens
    @GetMapping
    public List<AnimalImageResponse> findByAnimal(
            @PathVariable UUID animalId
    ) {
        return imageService.findByAnimal(animalId);
    }

    // Excluir imagem
    @DeleteMapping("/{imageId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID animalId,
            @PathVariable UUID imageId,
            Authentication authentication
    ) {
        String email = authentication.getName();
        boolean isAdmin = isAdmin(authentication);

        imageService.delete(animalId, imageId, email, isAdmin);
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(role -> role.equals("ROLE_ADMIN"));
    }
}
