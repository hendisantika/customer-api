CREATE TABLE provinces
(
    id   BIGINT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE cities
(
    id          BIGINT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    province_id BIGINT       NOT NULL REFERENCES provinces (id),
    CONSTRAINT uk_cities_province_name UNIQUE (province_id, name)
);

CREATE TABLE customers
(
    id                   UUID PRIMARY KEY,
    full_name            VARCHAR(150) NOT NULL,
    nik                  VARCHAR(16)  NOT NULL,
    birth_place          VARCHAR(100) NOT NULL,
    birth_date           DATE         NOT NULL,
    gender               VARCHAR(10)  NOT NULL CHECK (gender IN ('MALE', 'FEMALE')),
    email                VARCHAR(150) NOT NULL,
    phone                VARCHAR(15)  NOT NULL,
    address              TEXT         NOT NULL,
    city_id              BIGINT       NOT NULL REFERENCES cities (id),
    postal_code          VARCHAR(5)   NOT NULL,
    username             VARCHAR(20)  NOT NULL,
    password_hash        VARCHAR(100) NOT NULL,
    subscribe_newsletter BOOLEAN      NOT NULL DEFAULT FALSE,
    terms_accepted_at    TIMESTAMPTZ  NOT NULL,
    status               VARCHAR(30)  NOT NULL DEFAULT 'PENDING_VERIFICATION',
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uk_customers_nik UNIQUE (nik),
    CONSTRAINT uk_customers_email UNIQUE (email),
    CONSTRAINT uk_customers_phone UNIQUE (phone),
    CONSTRAINT uk_customers_username UNIQUE (username)
);

CREATE INDEX idx_customers_city_id ON customers (city_id);
CREATE INDEX idx_customers_created_at ON customers (created_at DESC);
