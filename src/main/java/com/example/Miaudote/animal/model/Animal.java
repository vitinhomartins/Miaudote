
package com.example.Miaudote.animal.model;

import com.example.Miaudote.user.model.User;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "animals")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AnimalSpecies species;

    @Column(length = 100)
    private String breed;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AnimalSex sex;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AnimalSize size;

    private LocalDate birthDate;

    @Column(nullable = false, length = 2000)
    private String description;

    private Boolean vaccinated;

    private Boolean neutered;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 2)
    private String state;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AnimalStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Animal() {
    }

    public Animal(
            String name,
            AnimalSpecies species,
            String breed,
            AnimalSex sex,
            AnimalSize size,
            LocalDate birthDate,
            String description,
            Boolean vaccinated,
            Boolean neutered,
            String city,
            String state,
            User createdBy
    ) {
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.sex = sex;
        this.size = size;
        this.birthDate = birthDate;
        this.description = description;
        this.vaccinated = vaccinated;
        this.neutered = neutered;
        this.city = city;
        this.state = state;
        this.createdBy = createdBy;
        this.status = AnimalStatus.AVAILABLE;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void updateInformation(
            String name,
            String breed,
            AnimalSex sex,
            AnimalSize size,
            LocalDate birthDate,
            String description,
            Boolean vaccinated,
            Boolean neutered,
            String city,
            String state
    ) {
        this.name = name;
        this.breed = breed;
        this.sex = sex;
        this.size = size;
        this.birthDate = birthDate;
        this.description = description;
        this.vaccinated = vaccinated;
        this.neutered = neutered;
        this.city = city;
        this.state = state;
    }

    public void updateStatus(AnimalStatus status) {
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public AnimalSpecies getSpecies() {
        return species;
    }

    public String getBreed() {
        return breed;
    }

    public AnimalSex getSex() {
        return sex;
    }

    public AnimalSize getSize() {
        return size;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getDescription() {
        return description;
    }

    public Boolean getVaccinated() {
        return vaccinated;
    }

    public Boolean getNeutered() {
        return neutered;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public AnimalStatus getStatus() {
        return status;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
