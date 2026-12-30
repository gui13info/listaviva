CREATE TABLE listaviva.shopping_lists (
    id uuid PRIMARY KEY,
    creation_order bigint GENERATED ALWAYS AS IDENTITY UNIQUE,
    name text NOT NULL CHECK (char_length(name) BETWEEN 1 AND 120 AND name !~ '^[[:space:]]|[[:space:]]$')
);

CREATE TABLE listaviva.items (
    id uuid PRIMARY KEY,
    list_id uuid NOT NULL REFERENCES listaviva.shopping_lists (id),
    creation_order bigint GENERATED ALWAYS AS IDENTITY,
    name text NOT NULL CHECK (char_length(name) BETWEEN 1 AND 120 AND name !~ '^[[:space:]]|[[:space:]]$'),
    quantity numeric NOT NULL CHECK (quantity > 0 AND quantity <= 999999999.999 AND scale(quantity) <= 3),
    unit text NOT NULL CHECK (char_length(unit) BETWEEN 1 AND 20 AND unit !~ '^[[:space:]]|[[:space:]]$'),
    UNIQUE (list_id, creation_order)
);

GRANT SELECT, INSERT (id, name) ON listaviva.shopping_lists TO listaviva_app;
GRANT SELECT, INSERT (id, list_id, name, quantity, unit), UPDATE (name, quantity, unit), DELETE
    ON listaviva.items TO listaviva_app;
