
CREATE TABLE animals (
                         id UUID PRIMARY KEY,

                         name VARCHAR(100) NOT NULL,
                         species VARCHAR(10) NOT NULL,
                         breed VARCHAR(100),

                         sex VARCHAR(10) NOT NULL,
                         size VARCHAR(10) NOT NULL,
                         birth_date DATE,

                         description VARCHAR(2000) NOT NULL,

                         vaccinated BOOLEAN,
                         neutered BOOLEAN,

                         city VARCHAR(100) NOT NULL,
                         state VARCHAR(2) NOT NULL,

                         status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',

                         created_by UUID NOT NULL,

                         created_at TIMESTAMP NOT NULL,
                         updated_at TIMESTAMP NOT NULL,

                         CONSTRAINT fk_animal_user
                             FOREIGN KEY (created_by)
                                 REFERENCES users(id),

                         CONSTRAINT chk_animal_species
                             CHECK (species IN ('DOG', 'CAT')),

                         CONSTRAINT chk_animal_sex
                             CHECK (sex IN ('MALE', 'FEMALE', 'UNKNOWN')),

                         CONSTRAINT chk_animal_size
                             CHECK (size IN ('SMALL', 'MEDIUM', 'LARGE')),

    CONSTRAINT chk_animal_status
        CHECK (status IN (
            'AVAILABLE',
            'IN_ADOPTION',
            'ADOPTED',
            'INACTIVE'
        ))
);

CREATE INDEX idx_animals_species
    ON animals(species);

CREATE INDEX idx_animals_status
    ON animals(status);

CREATE INDEX idx_animals_city_state
    ON animals(city, state);

CREATE INDEX idx_animals_created_by
    ON animals(created_by);
