CREATE TABLE users
(
    id         BIGSERIAL PRIMARY KEY,
    email      VARCHAR(100) NOT NULL UNIQUE,
    -- VARCHAR(255): BCrypt hashes are 60 chars; Argon2/scrypt encodings can reach 130+.
    password   VARCHAR(255) NOT NULL,
    name       VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE short_urls
(
    id           BIGSERIAL PRIMARY KEY,
    short_key    VARCHAR(10)  NOT NULL UNIQUE,
    original_url TEXT         NOT NULL,
    is_private   BOOLEAN      NOT NULL DEFAULT FALSE,
    expires_at   TIMESTAMPTZ,
    created_by   BIGINT REFERENCES users (id),
    click_count  BIGINT       NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
