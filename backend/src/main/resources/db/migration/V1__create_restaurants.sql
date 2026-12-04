CREATE TABLE restaurants (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name             VARCHAR(120)  NOT NULL,
    slug             VARCHAR(80)   NOT NULL UNIQUE,
    vat_rate         NUMERIC(5, 2) NOT NULL DEFAULT 10 CHECK (vat_rate >= 0 AND vat_rate <= 100),
    target_food_cost NUMERIC(5, 2) NOT NULL DEFAULT 30 CHECK (target_food_cost > 0 AND target_food_cost <= 100),
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now()
);
