package com.example.Miaudote.adoption.repository;

import com.example.Miaudote.adoption.model.AdoptionRequest;
import com.example.Miaudote.adoption.model.AdoptionStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

import java.util.List;

public interface AdoptionRepository
        extends JpaRepository<AdoptionRequest, UUID> {

    // Listar solicitações feitas por um usuário
    Page<AdoptionRequest> findAllByRequester_Id(
            UUID requesterId,
            Pageable pageable
    );

    // Listar solicitações recebidas para um animal
    Page<AdoptionRequest> findAllByAnimal_Id(
            UUID animalId,
            Pageable pageable
    );

    List<AdoptionRequest> findAllByAnimal_IdAndStatus(
            UUID animalId,
            AdoptionStatus status
    );

    // Verificar se já existe uma solicitação ativa
    boolean existsByRequester_IdAndAnimal_IdAndStatusIn(
            UUID requesterId,
            UUID animalId,
            Collection<AdoptionStatus> statuses
    );
}