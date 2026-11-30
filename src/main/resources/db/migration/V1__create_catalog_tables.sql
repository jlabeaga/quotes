CREATE TABLE quotes.school (
    id      VARCHAR(64)  PRIMARY KEY,
    name    VARCHAR(255) NOT NULL,
    country VARCHAR(2)   NOT NULL,
    address VARCHAR(500) NOT NULL
);

CREATE TABLE quotes.course (
    id         VARCHAR(64)   PRIMARY KEY,
    type       VARCHAR(32)   NOT NULL,
    name       VARCHAR(255)  NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    school_id  VARCHAR(64)   NOT NULL REFERENCES quotes.school (id)
);

CREATE TABLE quotes.accommodation (
    id         VARCHAR(64)   PRIMARY KEY,
    name       VARCHAR(255)  NOT NULL,
    address    VARCHAR(500)  NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    school_id  VARCHAR(64)   NOT NULL REFERENCES quotes.school (id)
);

CREATE TABLE quotes.insurance (
    id          VARCHAR(64)   PRIMARY KEY,
    name        VARCHAR(255)  NOT NULL,
    description VARCHAR(1000),
    unit_price  NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    school_id   VARCHAR(64)   NOT NULL REFERENCES quotes.school (id)
);

CREATE TABLE quotes.transport (
    id         VARCHAR(64)   PRIMARY KEY,
    type       VARCHAR(32)   NOT NULL,
    name       VARCHAR(255)  NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL CHECK (unit_price >= 0),
    school_id  VARCHAR(64)   NOT NULL REFERENCES quotes.school (id)
);
