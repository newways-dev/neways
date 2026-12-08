--liquibase formatted sql

--changeset kate:0011-cart
CREATE TABLE cart (
    id          UUID        PRIMARY KEY DEFAULT uuidv7(),
    token       UUID        NOT NULL UNIQUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

--changeset kate:0012-cart-item
CREATE TABLE cart_item (
    cart_id     UUID        NOT NULL REFERENCES cart (id) ON DELETE CASCADE,
    variant_id  UUID        NOT NULL REFERENCES product_variant (id),
    quantity    INTEGER     NOT NULL CHECK (quantity BETWEEN 1 AND 99),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (cart_id, variant_id)
);
