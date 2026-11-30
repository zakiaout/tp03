BEGIN;

ALTER TABLE livre ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS utilisateur (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(64) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    etudiant_id BIGINT UNIQUE REFERENCES etudiant(id),
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS utilisateur_role (
    utilisateur_id BIGINT NOT NULL REFERENCES utilisateur(id),
    role VARCHAR(20) NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    PRIMARY KEY (utilisateur_id, role)
);

COMMIT;

