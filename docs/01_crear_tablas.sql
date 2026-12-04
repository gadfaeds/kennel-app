-- =====================================================================
-- 01_crear_tablas.sql  |  Proyecto Dog Kennels (PostgreSQL)
-- Antes de ejecutar: crea la base "dog_kennels" en pgAdmin
-- (clic derecho en Databases > Create > Database), selecciónala y
-- abre el Query Tool. Este script se puede correr varias veces.
-- =====================================================================

DROP VIEW  IF EXISTS v_saldos_pendientes;
DROP TABLE IF EXISTS payments, adoption_requests, users, roles,
                     treatments, treatment_types, dogs_in_kennels,
                     kennels, dogs, people, types_of_people,
                     sizes, breeds CASCADE;

-- ---------------------------------------------------------------------
-- Catálogos (tablas "padre" sin dependencias)
-- ---------------------------------------------------------------------
CREATE TABLE breeds (
    breed_code  VARCHAR(15)  PRIMARY KEY,
    breed_name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE sizes (
    size_code         VARCHAR(15)  PRIMARY KEY,
    size_description  VARCHAR(100) NOT NULL
);

CREATE TABLE types_of_people (
    people_type_code         VARCHAR(15)  PRIMARY KEY,
    people_type_description  VARCHAR(100) NOT NULL
);

CREATE TABLE treatment_types (
    treatment_type_code         VARCHAR(15)  PRIMARY KEY,
    treatment_type_description  VARCHAR(120) NOT NULL
);

CREATE TABLE roles (
    role_id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    role_name         VARCHAR(40)  NOT NULL UNIQUE,
    role_description  VARCHAR(150)
);

CREATE TABLE kennels (
    kennel_id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    capacity       INTEGER       NOT NULL,
    daily_charge   NUMERIC(10,2) NOT NULL DEFAULT 0,
    other_details  TEXT,
    CONSTRAINT ck_kennels_capacity CHECK (capacity > 0),
    CONSTRAINT ck_kennels_charge   CHECK (daily_charge >= 0)
);

-- ---------------------------------------------------------------------
-- People
-- ---------------------------------------------------------------------
CREATE TABLE people (
    person_id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    people_type_code  VARCHAR(15) NOT NULL,
    first_name        VARCHAR(50) NOT NULL,
    last_name         VARCHAR(50) NOT NULL,
    street            VARCHAR(120),
    city              VARCHAR(60),
    state             VARCHAR(60),
    zip_code          VARCHAR(20),
    email_address     VARCHAR(120) UNIQUE,
    home_phone        VARCHAR(25),
    cell_number       VARCHAR(25),
    other_details     TEXT,
    CONSTRAINT fk_people_type
        FOREIGN KEY (people_type_code) REFERENCES types_of_people (people_type_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_people_email CHECK (email_address IS NULL OR email_address LIKE '%_@_%._%')
);

-- ---------------------------------------------------------------------
-- Dogs
-- ---------------------------------------------------------------------
CREATE TABLE dogs (
    dog_id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    breed_code     VARCHAR(15)  NOT NULL,
    person_id      INTEGER,
    size_code      VARCHAR(15)  NOT NULL,
    abandoned_yn   CHAR(1)      NOT NULL DEFAULT 'N',
    name           VARCHAR(80)  NOT NULL,
    exhibitions    TEXT,
    titles         TEXT,
    age            INTEGER,
    date_of_birth  DATE,
    gender         VARCHAR(15),
    weight         NUMERIC(6,2),
    date_arrived   DATE DEFAULT CURRENT_DATE,
    date_adopted   DATE,
    date_departed  DATE,
    selling_price  NUMERIC(10,2),
    other_details  TEXT,
    CONSTRAINT fk_dogs_breed
        FOREIGN KEY (breed_code) REFERENCES breeds (breed_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_dogs_person
        FOREIGN KEY (person_id) REFERENCES people (person_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_dogs_size
        FOREIGN KEY (size_code) REFERENCES sizes (size_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_dogs_abandoned CHECK (abandoned_yn IN ('Y','N')),
    CONSTRAINT ck_dogs_age       CHECK (age >= 0),
    CONSTRAINT ck_dogs_weight    CHECK (weight > 0),
    CONSTRAINT ck_dogs_price     CHECK (selling_price >= 0),
    CONSTRAINT ck_dogs_gender    CHECK (gender IN ('Male','Female')),
    CONSTRAINT ck_dogs_adopted   CHECK (date_adopted  IS NULL OR date_adopted  >= date_arrived),
    CONSTRAINT ck_dogs_departed  CHECK (date_departed IS NULL OR date_departed >= date_arrived)
);

-- ---------------------------------------------------------------------
-- Dogs_in_Kennels (PK compuesta)
-- ---------------------------------------------------------------------
CREATE TABLE dogs_in_kennels (
    dog_id      INTEGER NOT NULL,
    kennel_id   INTEGER NOT NULL,
    date_from   DATE    NOT NULL,
    date_to     DATE,
    amount_due  NUMERIC(10,2) DEFAULT 0,
    comments    TEXT,
    CONSTRAINT pk_dogs_in_kennels PRIMARY KEY (dog_id, kennel_id, date_from),
    CONSTRAINT fk_dik_dog
        FOREIGN KEY (dog_id) REFERENCES dogs (dog_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_dik_kennel
        FOREIGN KEY (kennel_id) REFERENCES kennels (kennel_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_dik_dates  CHECK (date_to >= date_from),
    CONSTRAINT ck_dik_amount CHECK (amount_due >= 0)
);

-- ---------------------------------------------------------------------
-- Treatments
-- ---------------------------------------------------------------------
CREATE TABLE treatments (
    treatment_id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dog_id               INTEGER NOT NULL,
    person_id            INTEGER NOT NULL,
    treatment_type_code  VARCHAR(15) NOT NULL,
    date_of_treatment    DATE NOT NULL DEFAULT CURRENT_DATE,
    cost_of_treatment    NUMERIC(10,2) DEFAULT 0,
    other_details        TEXT,
    CONSTRAINT fk_treat_dog
        FOREIGN KEY (dog_id) REFERENCES dogs (dog_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_treat_person
        FOREIGN KEY (person_id) REFERENCES people (person_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_treat_type
        FOREIGN KEY (treatment_type_code) REFERENCES treatment_types (treatment_type_code)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_treat_cost CHECK (cost_of_treatment >= 0)
);

-- ---------------------------------------------------------------------
-- Users (acceso al sistema)
-- ---------------------------------------------------------------------
CREATE TABLE users (
    user_id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    person_id      INTEGER      NOT NULL UNIQUE,
    role_id        INTEGER      NOT NULL,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_person
        FOREIGN KEY (person_id) REFERENCES people (person_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_users_role
        FOREIGN KEY (role_id) REFERENCES roles (role_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
);

-- ---------------------------------------------------------------------
-- Adoption_Requests
-- ---------------------------------------------------------------------
CREATE TABLE adoption_requests (
    request_id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dog_id          INTEGER     NOT NULL,
    person_id       INTEGER     NOT NULL,
    request_date    DATE        NOT NULL DEFAULT CURRENT_DATE,
    request_status  VARCHAR(20) NOT NULL DEFAULT 'Pending',
    reviewed_by     INTEGER,
    review_date     DATE,
    comments        TEXT,
    CONSTRAINT fk_adopt_dog
        FOREIGN KEY (dog_id) REFERENCES dogs (dog_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_adopt_person
        FOREIGN KEY (person_id) REFERENCES people (person_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_adopt_reviewer
        FOREIGN KEY (reviewed_by) REFERENCES people (person_id)
        ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT ck_adopt_status CHECK (request_status IN ('Pending','Approved','Rejected','Cancelled')),
    CONSTRAINT ck_adopt_review_date CHECK (review_date IS NULL OR review_date >= request_date),
    CONSTRAINT ck_adopt_reviewer_distinct CHECK (reviewed_by IS NULL OR reviewed_by <> person_id)
);

-- ---------------------------------------------------------------------
-- Payments (FK compuesta hacia Dogs_in_Kennels)
-- ---------------------------------------------------------------------
CREATE TABLE payments (
    payment_id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dog_id          INTEGER NOT NULL,
    kennel_id       INTEGER NOT NULL,
    date_from       DATE    NOT NULL,
    payment_date    DATE    NOT NULL DEFAULT CURRENT_DATE,
    payment_amount  NUMERIC(10,2) NOT NULL,
    payment_method  VARCHAR(30),
    reference       VARCHAR(100),
    comments        TEXT,
    CONSTRAINT fk_pay_stay
        FOREIGN KEY (dog_id, kennel_id, date_from)
        REFERENCES dogs_in_kennels (dog_id, kennel_id, date_from)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT ck_pay_amount CHECK (payment_amount > 0),
    CONSTRAINT ck_pay_method CHECK (payment_method IN ('Cash','Card','Transfer'))
);

-- ---------------------------------------------------------------------
-- Vista de apoyo: saldos pendientes por estancia
-- ---------------------------------------------------------------------
CREATE VIEW v_saldos_pendientes AS
SELECT  s.dog_id, d.name AS dog_name, s.kennel_id, s.date_from,
        s.amount_due,
        COALESCE(SUM(p.payment_amount), 0)                 AS total_pagado,
        s.amount_due - COALESCE(SUM(p.payment_amount), 0)  AS saldo_pendiente
FROM    dogs_in_kennels s
JOIN    dogs d ON d.dog_id = s.dog_id
LEFT JOIN payments p
       ON p.dog_id = s.dog_id AND p.kennel_id = s.kennel_id AND p.date_from = s.date_from
GROUP BY s.dog_id, d.name, s.kennel_id, s.date_from, s.amount_due;
