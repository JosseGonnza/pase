CREATE TABLE categories (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    restaurant_id BIGINT      NOT NULL REFERENCES restaurants (id),
    name          VARCHAR(80) NOT NULL,
    position      INTEGER     NOT NULL DEFAULT 0,
    UNIQUE (restaurant_id, name)
);

CREATE TABLE dishes (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    restaurant_id    BIGINT         NOT NULL REFERENCES restaurants (id),
    category_id      BIGINT REFERENCES categories (id),
    name             VARCHAR(120)   NOT NULL,
    description      TEXT,
    sale_price       NUMERIC(10, 2) NOT NULL CHECK (sale_price > 0),
    target_food_cost NUMERIC(5, 2) CHECK (target_food_cost > 0 AND target_food_cost <= 100),
    image_url        VARCHAR(500),
    published        BOOLEAN        NOT NULL DEFAULT FALSE,
    archived         BOOLEAN        NOT NULL DEFAULT FALSE,
    position         INTEGER        NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX dishes_restaurant_id_idx ON dishes (restaurant_id);
CREATE INDEX dishes_category_id_idx ON dishes (category_id);

CREATE TABLE dish_lines (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dish_id             BIGINT         NOT NULL REFERENCES dishes (id) ON DELETE CASCADE,
    component_id        BIGINT         NOT NULL REFERENCES components (id),
    quantity            NUMERIC(10, 3) NOT NULL CHECK (quantity > 0),
    removable           BOOLEAN        NOT NULL,
    substitute_id       BIGINT REFERENCES components (id),
    substitute_quantity NUMERIC(10, 3) CHECK (substitute_quantity > 0),
    position            INTEGER        NOT NULL,
    CHECK (substitute_id <> component_id),
    CHECK (substitute_quantity IS NULL OR substitute_id IS NOT NULL)
);

CREATE INDEX dish_lines_dish_id_idx ON dish_lines (dish_id);
CREATE INDEX dish_lines_component_id_idx ON dish_lines (component_id);
CREATE INDEX dish_lines_substitute_id_idx ON dish_lines (substitute_id);
