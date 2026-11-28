package com.example.Miaudote.adoption.service;

import com.example.Miaudote.adoption.dto.AdoptionRequestDto;
import com.example.Miaudote.adoption.dto.AdoptionResponse;
import com.example.Miaudote.adoption.model.AdoptionRequest;
import com.example.Miaudote.adoption.model.AdoptionStatus;
import com.example.Miaudote.adoption.repository.AdoptionRepository;

import com.example.Miaudote.animal.model.Animal;
import com.example.Miaudote.animal.model.AnimalStatus;
import com.example.Miaudote.animal.repository.AnimalRepository;

import com.example.Miaudote.user.model.User;
import com.example.Miaudote.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

@Service
public class AdoptionService {

    private final AdoptionRepository adoptionRepository;
    private final AnimalRepository animalRepository;
    private final UserRepository userRepository;

    public AdoptionService(
            AdoptionRepository adoptionRepository,
            AnimalRepository animalRepository,
            UserRepository userRepository
    ) {
        this.adoptionRepository = adoptionRepository;
        this.animalRepository = animalRepository;
        this.userRepository = userRepository;
    }

    // Criar solicitação de adoção
    @Transactional
    public AdoptionResponse create(
            AdoptionRequestDto request,
            String email
    ) {

        User requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        Animal animal = animalRepository.findById(request.animalId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal não encontrado"
                ));

        // Verificar se o animal está disponível
        if (animal.getStatus() != AnimalStatus.AVAILABLE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este animal não está disponível para adoção"
            );
        }

        // Impedir que o protetor solicite seu próprio animal
        if (animal.getCreatedBy().getId().equals(requester.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não pode solicitar a adoção do seu próprio animal"
            );
        }

        // Verificar solicitações duplicadas
        boolean alreadyRequested =
                adoptionRepository.existsByRequester_IdAndAnimal_IdAndStatusIn(
                        requester.getId(),
                        animal.getId(),
                        List.of(
                                AdoptionStatus.PENDING,
                                AdoptionStatus.APPROVED
                        )
                );

        if (alreadyRequested) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você já possui uma solicitação ativa para este animal"
            );
        }

        AdoptionRequest adoptionRequest =
                new AdoptionRequest(requester, animal);

        AdoptionRequest saved =
                adoptionRepository.save(adoptionRequest);

        return AdoptionResponse.from(saved);
    }


    @Transactional
    public AdoptionResponse decide(
            UUID adoptionId,
            AdoptionStatus newStatus,
            String email,
            boolean isAdmin
    ) {

        AdoptionRequest request = adoptionRepository.findById(adoptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Solicitação não encontrada"
                ));

        Animal animal = request.getAnimal();

        boolean isOwner = animal.getCreatedBy()
                .getEmail()
                .equals(email);

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para decidir esta solicitação"
            );
        }

        if (request.getStatus() != AdoptionStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta solicitação já foi decidida ou cancelada"
            );
        }

        if (newStatus != AdoptionStatus.APPROVED
                && newStatus != AdoptionStatus.REJECTED) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Decisão inválida"
            );
        }

        if (newStatus == AdoptionStatus.APPROVED) {

            if (animal.getStatus() != AnimalStatus.AVAILABLE) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Este animal não está mais disponível"
                );
            }

            List<AdoptionRequest> pendingRequests =
                    adoptionRepository.findAllByAnimal_IdAndStatus(
                            animal.getId(),
                            AdoptionStatus.PENDING
                    );

            for (AdoptionRequest pending : pendingRequests) {
                if (!pending.getId().equals(request.getId())) {
                    pending.updateStatus(AdoptionStatus.REJECTED);
                }
            }

            animal.updateStatus(AnimalStatus.IN_ADOPTION);
        }

        request.updateStatus(newStatus);

        return AdoptionResponse.from(
                adoptionRepository.save(request)
        );
    }


    @Transactional
    public AdoptionResponse complete(
            UUID adoptionId,
            String email,
            boolean isAdmin
    ) {

        AdoptionRequest request = adoptionRepository.findById(adoptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Solicitação não encontrada"
                ));

        Animal animal = request.getAnimal();

        // Verificar se o usuário é o responsável pelo animal
        boolean isOwner = animal.getCreatedBy()
                .getEmail()
                .equals(email);

        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para concluir esta adoção"
            );
        }

        // Somente solicitações aprovadas podem ser concluídas
        if (request.getStatus() != AdoptionStatus.APPROVED) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Somente solicitações aprovadas podem ser concluídas"
            );
        }

        // O animal precisa estar em processo de adoção
        if (animal.getStatus() != AnimalStatus.IN_ADOPTION) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Este animal não está em processo de adoção"
            );
        }

        // Finalizar a adoção
        animal.updateStatus(AnimalStatus.ADOPTED);

        return AdoptionResponse.from(request);
    }


    @Transactional
    public AdoptionResponse cancel(
            UUID adoptionId,
            String email
    ) {

        AdoptionRequest request = adoptionRepository.findById(adoptionId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Solicitação não encontrada"
                ));

        // Verifica se a solicitação pertence ao usuário
        if (!request.getRequester().getEmail().equals(email)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não pode cancelar uma solicitação de outro usuário"
            );
        }

        // Só solicitações pendentes podem ser canceladas
        if (request.getStatus() != AdoptionStatus.PENDING) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Somente solicitações pendentes podem ser canceladas"
            );
        }

        request.updateStatus(AdoptionStatus.CANCELLED);

        return AdoptionResponse.from(
                adoptionRepository.save(request)
        );
    }


    // Listar solicitações feitas pelo usuário
    @Transactional(readOnly = true)
    public Page<AdoptionResponse> findMyRequests(
            String email,
            Pageable pageable
    ) {

        User requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuário não encontrado"
                ));

        return adoptionRepository
                .findAllByRequester_Id(requester.getId(), pageable)
                .map(AdoptionResponse::from);
    }


    // Listar solicitações recebidas pelo protetor
    @Transactional(readOnly = true)
    public Page<AdoptionResponse> findReceivedRequests(
            UUID animalId,
            String email,
            Pageable pageable
    ) {

        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Animal não encontrado"
                ));

        boolean isOwner = animal.getCreatedBy()
                .getEmail()
                .equals(email);

        if (!isOwner) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para visualizar estas solicitações"
            );
        }

        return adoptionRepository
                .findAllByAnimal_Id(animalId, pageable)
                .map(AdoptionResponse::from);
    }
}