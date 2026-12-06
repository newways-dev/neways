--liquibase formatted sql

--changeset kate:0008-app-user
CREATE TABLE app_user (
    id             UUID         PRIMARY KEY DEFAULT uuidv7(),
    email          VARCHAR(254) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX app_user_email_lower_idx ON app_user (lower(email));

--changeset kate:0009-role
CREATE TABLE role (
    code  VARCHAR(30) PRIMARY KEY
);

INSERT INTO role (code) VALUES
    ('USER'),
    ('ADMIN');

--changeset kate:0010-user-role
CREATE TABLE user_role (
    user_id     UUID        NOT NULL REFERENCES app_user (id),
    role_code   VARCHAR(30) NOT NULL REFERENCES role (code),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, role_code)
);
