
package com.example.Miaudote.animal.service;

import com.example.Miaudote.animal.dto.AnimalImageResponse;
import com.example.Miaudote.animal.model.Animal;
import com.example.Miaudote.animal.model.AnimalImage;
import com.example.Miaudote.animal.repository.AnimalImageRepository;
import com.example.Miaudote.animal.repository.AnimalRepository;
import com.example.Miaudote.config.CloudinaryService;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AnimalImageService {

    private final AnimalImageRepository imageRepository;
    private final AnimalRepository animalRepository;
    private final CloudinaryService cloudinaryService;

    public AnimalImageService(
            AnimalImageRepository imageRepository,
            AnimalRepository animalRepository,
            CloudinaryService cloudinaryService
    ) {
        this.imageRepository = imageRepository;
        this.animalRepository = animalRepository;
        this.cloudinaryService = cloudinaryService;
    }

    // Enviar uma imagem para um animal
    @Transactional
    public AnimalImageResponse upload(
            UUID animalId,
            MultipartFile file,
            String email,
            boolean isAdmin
    ) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() ->
                        new RuntimeException("Animal não encontrado"));

        // Verifica se o usuário pode adicionar imagens
        if (!isAdmin &&
                !animalRepository.existsByIdAndCreatedByEmail(animalId, email)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para adicionar imagens a este animal."
            );
        }

        // Envia a imagem para o Cloudinary
        Map uploadResult = cloudinaryService.uploadImage(file);

        String imageUrl = uploadResult.get("secure_url").toString();
        String publicId = uploadResult.get("public_id").toString();

        // Cria a entidade da imagem
        AnimalImage image = new AnimalImage(animal, imageUrl, publicId);

        // Salva no PostgreSQL
        AnimalImage savedImage = imageRepository.save(image);

        return AnimalImageResponse.from(savedImage);
    }

    // Buscar todas as imagens de um animal
    @Transactional(readOnly = true)
    public List<AnimalImageResponse> findByAnimal(UUID animalId) {

        if (!animalRepository.existsById(animalId)) {
            throw new RuntimeException("Animal não encontrado");
        }

        return imageRepository.findAllByAnimal_Id(animalId)
                .stream()
                .map(AnimalImageResponse::from)
                .toList();
    }

    // Excluir uma imagem de um animal
    @Transactional
    public void delete(
            UUID animalId,
            UUID imageId,
            String email,
            boolean isAdmin
    ) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() ->
                        new RuntimeException("Animal não encontrado"));

        // Verifica se o usuário pode excluir imagens
        if (!isAdmin &&
                !animalRepository.existsByIdAndCreatedByEmail(animalId, email)) {
            throw new AccessDeniedException(
                    "Você não tem permissão para excluir imagens deste animal."
            );
        }

        // Busca a imagem
        AnimalImage image = imageRepository.findById(imageId)
                .orElseThrow(() ->
                        new RuntimeException("Imagem não encontrada"));

        // Confere se a imagem pertence ao animal informado
        if (!image.getAnimal().getId().equals(animal.getId())) {
            throw new IllegalArgumentException(
                    "Esta imagem não pertence ao animal informado."
            );
        }

        // Confere se existe o identificador do Cloudinary
        if (image.getPublicId() == null || image.getPublicId().isBlank()) {
            throw new IllegalStateException(
                    "Esta imagem não possui identificador no Cloudinary."
            );
        }

        // Exclui do Cloudinary
        cloudinaryService.deleteImage(image.getPublicId());

        // Exclui do PostgreSQL
        imageRepository.delete(image);
    }
}
