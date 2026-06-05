-- Baseline schema: vehicle type registry + vehicles.
-- Type-specific specs live in JSONB validated against the type's attribute schema,
-- so new vehicle types can be added as data — no migration, no code change.

CREATE TABLE vehicle_type (
    id               BIGSERIAL PRIMARY KEY,
    type_key         VARCHAR(50)  UNIQUE NOT NULL,
    labels           JSONB        NOT NULL,
    attribute_schema JSONB        NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE vehicle (
    id          BIGSERIAL PRIMARY KEY,
    type_id     BIGINT       NOT NULL REFERENCES vehicle_type (id),
    brand       VARCHAR(100) NOT NULL,
    model       VARCHAR(100) NOT NULL,
    year        INT          NOT NULL,
    price_cents BIGINT       NOT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'AVAILABLE',
    attributes  JSONB        NOT NULL DEFAULT '{}',
    image_url   TEXT,
    version     BIGINT       NOT NULL DEFAULT 0,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_vehicle_type_status ON vehicle (type_id, status);
CREATE INDEX idx_vehicle_price ON vehicle (price_cents);
CREATE INDEX idx_vehicle_brand ON vehicle (brand);

-- Indexing strategy: btree on common columns covers the prototype's scale.
-- JSONB attributes that prove hot for filtering get promoted to generated
-- columns with their own btree index, e.g.:
--   ALTER TABLE vehicle ADD COLUMN range_km INT
--     GENERATED ALWAYS AS ((attributes->>'range_km')::int) STORED;
