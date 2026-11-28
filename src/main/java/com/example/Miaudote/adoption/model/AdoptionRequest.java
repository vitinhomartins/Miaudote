package com.example.Miaudote.adoption.model;

import com.example.Miaudote.animal.model.Animal;
import com.example.Miaudote.user.model.User;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "adoption_requests")
public class AdoptionRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AdoptionStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected AdoptionRequest() {
    }

    public AdoptionRequest(User requester, Animal animal) {
        this.requester = requester;
        this.animal = animal;
        this.status = AdoptionStatus.PENDING;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public User getRequester() {
        return requester;
    }

    public Animal getAnimal() {
        return animal;
    }

    public AdoptionStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void updateStatus(AdoptionStatus status) {
        this.status = status;
    }
}