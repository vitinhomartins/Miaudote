
CREATE TABLE animal_images (
                               id UUID PRIMARY KEY,
                               animal_id UUID NOT NULL,
                               image_url VARCHAR(1000) NOT NULL,
                               created_at TIMESTAMP NOT NULL,

                               CONSTRAINT fk_animal_image
                                   FOREIGN KEY (animal_id)
                                       REFERENCES animals(id)
                                       ON DELETE CASCADE
);

CREATE INDEX idx_animal_images_animal
    ON animal_images(animal_id);
