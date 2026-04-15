-- V1: Initial schema

CREATE TABLE stores (
    id           BIGSERIAL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    region       VARCHAR(50)  NOT NULL,
    district     VARCHAR(50)  NOT NULL,
    address      VARCHAR(200),
    booking_url  VARCHAR(500) NOT NULL,
    booking_type VARCHAR(30)  NOT NULL DEFAULT 'NAVER',
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_stores_region          ON stores (region);
CREATE INDEX idx_stores_region_district ON stores (region, district);

CREATE TABLE themes (
    id           BIGSERIAL PRIMARY KEY,
    store_id     BIGINT       NOT NULL REFERENCES stores (id),
    name         VARCHAR(100) NOT NULL,
    genre        VARCHAR(50),
    difficulty   SMALLINT CHECK (difficulty BETWEEN 1 AND 5),
    min_players  SMALLINT,
    max_players  SMALLINT,
    duration_min SMALLINT,
    image_url    VARCHAR(500),
    description  TEXT,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_themes_store_id ON themes (store_id);

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(200) NOT NULL UNIQUE,
    password    VARCHAR(200),
    nickname    VARCHAR(50)  NOT NULL UNIQUE,
    provider    VARCHAR(20)  NOT NULL DEFAULT 'LOCAL',
    provider_id VARCHAR(200),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email    ON users (email);
CREATE INDEX idx_users_nickname ON users (nickname);

CREATE TABLE reviews (
    id         BIGSERIAL PRIMARY KEY,
    theme_id   BIGINT      NOT NULL REFERENCES themes (id),
    user_id    BIGINT      NOT NULL REFERENCES users (id),
    rating     SMALLINT    NOT NULL CHECK (rating BETWEEN 1 AND 5),
    content    TEXT,
    is_spoiler BOOLEAN     NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_reviews_theme_id ON reviews (theme_id);
CREATE INDEX idx_reviews_user_id  ON reviews (user_id);

CREATE TABLE review_tags (
    id             BIGSERIAL PRIMARY KEY,
    review_id      BIGINT NOT NULL REFERENCES reviews (id) ON DELETE CASCADE,
    tagged_user_id BIGINT NOT NULL REFERENCES users (id),
    UNIQUE (review_id, tagged_user_id)
);

CREATE TABLE visit_records (
    id         BIGSERIAL PRIMARY KEY,
    theme_id   BIGINT      NOT NULL REFERENCES themes (id),
    owner_id   BIGINT      NOT NULL REFERENCES users (id),
    visited_at DATE        NOT NULL,
    is_cleared BOOLEAN,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_visit_records_owner_id ON visit_records (owner_id);
CREATE INDEX idx_visit_records_theme_id ON visit_records (theme_id);

CREATE TABLE visit_companions (
    id              BIGSERIAL PRIMARY KEY,
    visit_record_id BIGINT NOT NULL REFERENCES visit_records (id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES users (id),
    UNIQUE (visit_record_id, user_id)
);

CREATE INDEX idx_visit_companions_user_id ON visit_companions (user_id);

CREATE TABLE availability_slots (
    id         BIGSERIAL PRIMARY KEY,
    theme_id   BIGINT      NOT NULL REFERENCES themes (id),
    slot_date  DATE        NOT NULL,
    slot_time  TIME        NOT NULL,
    available  BOOLEAN     NOT NULL,
    crawled_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (theme_id, slot_date, slot_time)
);

CREATE INDEX idx_availability_theme_date ON availability_slots (theme_id, slot_date);
