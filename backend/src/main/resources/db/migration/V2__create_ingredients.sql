CREATE TABLE components (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    restaurant_id BIGINT       NOT NULL REFERENCES restaurants (id),
    type          VARCHAR(20)  NOT NULL CHECK (type IN ('INGREDIENT', 'PREPARATION')),
    name          VARCHAR(120) NOT NULL,
    base_unit     VARCHAR(10)  NOT NULL CHECK (base_unit IN ('G', 'ML', 'UNIT')),
    archived      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CHECK (type = 'INGREDIENT' OR base_unit IN ('G', 'ML'))
);

CREATE UNIQUE INDEX components_restaurant_name_key ON components (restaurant_id, lower(name));

CREATE TABLE ingredients (
    id              BIGINT PRIMARY KEY REFERENCES components (id),
    purchase_format VARCHAR(40),
    pack_count      NUMERIC(10, 3) NOT NULL DEFAULT 1 CHECK (pack_count > 0),
    pack_size       NUMERIC(12, 3) NOT NULL CHECK (pack_size > 0),
    purchase_price  NUMERIC(10, 2) NOT NULL CHECK (purchase_price >= 0),
    yield_percent   NUMERIC(5, 2)  NOT NULL CHECK (yield_percent > 0 AND yield_percent <= 100),
    emoji           VARCHAR(16)
);

CREATE TABLE ingredient_allergens (
    ingredient_id BIGINT      NOT NULL REFERENCES ingredients (id) ON DELETE CASCADE,
    allergen      VARCHAR(20) NOT NULL CHECK (allergen IN ('GLUTEN', 'CRUSTACEANS', 'EGGS', 'FISH', 'PEANUTS',
                                                           'SOYBEANS', 'MILK', 'NUTS', 'CELERY', 'MUSTARD',
                                                           'SESAME', 'SULPHITES', 'LUPIN', 'MOLLUSCS')),
    PRIMARY KEY (ingredient_id, allergen)
);
