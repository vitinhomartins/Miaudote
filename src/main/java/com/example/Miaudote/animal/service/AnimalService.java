package com.example.Miaudote.animal.service;

import com.example.Miaudote.animal.dto.AnimalRequest;
import com.example.Miaudote.animal.dto.AnimalResponse;
import com.example.Miaudote.animal.model.Animal;
import com.example.Miaudote.animal.model.AnimalStatus;
import com.example.Miaudote.animal.repository.AnimalRepository;
import com.example.Miaudote.user.model.User;
import com.example.Miaudote.user.model.UserRole;
import com.example.Miaudote.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;

    public AnimalService(
            AnimalRepository animalRepository,
            UserRepository userRepository
    ) {
        this.animalRepository = animalRepository;
        this.userRepository = userRepository;
    }

    // Cadastrar animal
    @Transactional
    public AnimalResponse create(AnimalRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        Animal animal = new Animal(
                request.name(),
                request.species(),
                request.breed(),
                request.sex(),
                request.size(),
                request.birthDate(),
                request.description(),
                request.vaccinated(),
                request.neutered(),
                request.city(),
                request.state().toUpperCase(),
                user
        );

        Animal savedAnimal = animalRepository.save(animal);

        return AnimalResponse.from(savedAnimal);
    }

    // Listar animais disponíveis
    @Transactional(readOnly = true)
    public Page<AnimalResponse> findAvailable(Pageable pageable) {

        return animalRepository
                .findAllByStatus(AnimalStatus.AVAILABLE, pageable)
                .map(AnimalResponse::from);
    }

    // Buscar um animal pelo ID
    @Transactional(readOnly = true)
    public AnimalResponse findById(UUID id) {

        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal não encontrado"
                ));

        return AnimalResponse.from(animal);
    }

    // Atualizar informações do animal
    @Transactional
    public AnimalResponse update(
            UUID id,
            AnimalRequest request,
            String email,
            boolean isAdmin
    ) {

        Animal animal = findOwnedAnimal(id, email, isAdmin);

        animal.updateInformation(
                request.name(),
                request.breed(),
                request.sex(),
                request.size(),
                request.birthDate(),
                request.description(),
                request.vaccinated(),
                request.neutered(),
                request.city(),
                request.state().toUpperCase()
        );

        return AnimalResponse.from(animal);
    }

    // Desativar animal
    @Transactional
    public void deactivate(UUID id, String email, boolean isAdmin) {

        Animal animal = findOwnedAnimal(id, email, isAdmin);

        animal.updateStatus(AnimalStatus.INACTIVE);
    }

    // Verificar se o animal pertence ao usuário
    private Animal findOwnedAnimal(
            UUID id,
            String email,
            boolean isAdmin
    ) {

        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal não encontrado"
                ));

        boolean isOwner = animal.getCreatedBy()
                .getEmail()
                .equals(email);

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para modificar este animal"
            );
        }

        return animal;
    }
}