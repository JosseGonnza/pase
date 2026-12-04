CREATE TABLE preparations (
    id             BIGINT PRIMARY KEY REFERENCES components (id),
    yield_quantity NUMERIC(10, 3) NOT NULL CHECK (yield_quantity > 0),
    method         TEXT
);

CREATE TABLE preparation_lines (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    preparation_id BIGINT         NOT NULL REFERENCES preparations (id) ON DELETE CASCADE,
    component_id   BIGINT         NOT NULL REFERENCES components (id),
    quantity       NUMERIC(10, 3) NOT NULL CHECK (quantity > 0),
    position       INTEGER        NOT NULL,
    UNIQUE (preparation_id, component_id),
    CHECK (preparation_id <> component_id)
);

CREATE INDEX preparation_lines_component_id_idx ON preparation_lines (component_id);
