CREATE TABLE adoption_requests (
                                   id UUID PRIMARY KEY,

                                   requester_id UUID NOT NULL,
                                   animal_id UUID NOT NULL,

                                   status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                                   created_at TIMESTAMP NOT NULL,

                                   CONSTRAINT fk_adoption_request_user
                                       FOREIGN KEY (requester_id)
                                           REFERENCES users(id),

                                   CONSTRAINT fk_adoption_request_animal
                                       FOREIGN KEY (animal_id)
                                           REFERENCES animals(id),

                                   CONSTRAINT chk_adoption_request_status
                                       CHECK (status IN (
                                                         'PENDING',
                                                         'APPROVED',
                                                         'REJECTED',
                                                         'CANCELLED'
                                           ))
);

CREATE INDEX idx_adoption_requests_requester
    ON adoption_requests(requester_id);

CREATE INDEX idx_adoption_requests_animal
    ON adoption_requests(animal_id);

CREATE INDEX idx_adoption_requests_status
    ON adoption_requests(status);

CREATE UNIQUE INDEX uq_adoption_request_active
    ON adoption_requests(requester_id, animal_id)
    WHERE status IN ('PENDING', 'APPROVED');