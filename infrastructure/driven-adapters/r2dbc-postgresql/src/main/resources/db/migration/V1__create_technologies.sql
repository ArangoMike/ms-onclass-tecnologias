CREATE TABLE technologies (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name        VARCHAR(50) NOT NULL,
    description VARCHAR(90) NOT NULL
);

CREATE UNIQUE INDEX uq_technologies_lower_name ON technologies (lower(name));
