
package com.example.Miaudote.animal.model;

import com.example.Miaudote.animal.model.Animal;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "animal_images")
public class AnimalImage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @Column(name = "image_url", nullable = false, length = 1000)
    private String imageUrl;

    @Column(name = "public_id", length = 255)
    private String publicId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected AnimalImage() {
    }

    public AnimalImage(Animal animal, String imageUrl, String publicId) {
        this.animal = animal;
        this.imageUrl = imageUrl;
        this.publicId = publicId;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getPublicId() {
        return publicId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
