--liquibase formatted sql

--changeset kate:0001-currency
CREATE TABLE currency (
    code         CHAR(3)      PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    minor_units  SMALLINT     NOT NULL DEFAULT 2 CHECK (minor_units BETWEEN 0 AND 3)
);

INSERT INTO currency (code, name, minor_units) VALUES
    ('EUR', 'Euro', 2),
    ('USD', 'US Dollar', 2);

--changeset kate:0002-category
CREATE TABLE category (
    id          UUID         PRIMARY KEY DEFAULT uuidv7(),
    parent_id   UUID         REFERENCES category (id),
    name        VARCHAR(100) NOT NULL,
    slug        VARCHAR(100) NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (id <> parent_id)
);

CREATE INDEX category_parent_id_idx ON category (parent_id);

--changeset kate:0003-location
CREATE TABLE location (
    id            UUID         PRIMARY KEY DEFAULT uuidv7(),
    code          VARCHAR(10)  NOT NULL UNIQUE,
    name          VARCHAR(100) NOT NULL,
    country_code  CHAR(2)      NOT NULL,
    street        VARCHAR(200) NOT NULL,
    city          VARCHAR(100) NOT NULL,
    postal_code   VARCHAR(20)  NOT NULL,
    timezone      VARCHAR(50)  NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

--changeset kate:0004-product
CREATE TABLE product (
    id           UUID         PRIMARY KEY DEFAULT uuidv7(),
    category_id  UUID         NOT NULL REFERENCES category (id),
    name         VARCHAR(200) NOT NULL,
    brand        VARCHAR(100) NOT NULL,
    description  TEXT         NOT NULL,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX product_category_id_idx ON product (category_id);

--changeset kate:0005-product-variant
CREATE TABLE product_variant (
    id          UUID        PRIMARY KEY DEFAULT uuidv7(),
    product_id  UUID        NOT NULL REFERENCES product (id),
    sku         VARCHAR(64) NOT NULL UNIQUE,
    size        VARCHAR(30),
    color       VARCHAR(30),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX product_variant_product_id_idx ON product_variant (product_id);

--changeset kate:0006-variant-price
CREATE TABLE variant_price (
    variant_id     UUID          NOT NULL REFERENCES product_variant (id),
    currency_code  CHAR(3)       NOT NULL REFERENCES currency (code),
    amount         NUMERIC(12,2) NOT NULL CHECK (amount >= 0),
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ   NOT NULL DEFAULT now(),
    PRIMARY KEY (variant_id, currency_code)
);

--changeset kate:0007-stock
CREATE TABLE stock (
    variant_id   UUID        NOT NULL REFERENCES product_variant (id),
    location_id  UUID        NOT NULL REFERENCES location (id),
    quantity     INTEGER     NOT NULL CHECK (quantity >= 0),
    created_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (variant_id, location_id)
);
