
CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       name VARCHAR(120) NOT NULL,
                       email VARCHAR(180) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       created_at TIMESTAMP NOT NULL,

                       CONSTRAINT chk_user_role
                           CHECK (role IN ('USER', 'PROTECTOR', 'ADMIN'))
);
