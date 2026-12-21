-- V1__init_schema.sql
-- Core schema for Tomato delivery platform

CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    role        VARCHAR(20)  NOT NULL CHECK (role IN ('CUSTOMER','RESTAURANT','RIDER','ADMIN')),
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);

-- -------------------------------------------------------

CREATE TABLE customers (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    phone      VARCHAR(20),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------

CREATE TABLE restaurants (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    name       VARCHAR(150) NOT NULL,
    latitude   DOUBLE PRECISION NOT NULL,
    longitude  DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------

CREATE TABLE riders (
    id                   UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id              UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    capacity             INT  NOT NULL DEFAULT 2 CHECK (capacity > 0),
    active_order_count   INT  NOT NULL DEFAULT 0 CHECK (active_order_count >= 0),
    availability_status  VARCHAR(20) NOT NULL DEFAULT 'OFFLINE'
                             CHECK (availability_status IN ('AVAILABLE','UNAVAILABLE','OFFLINE')),
    last_location_update TIMESTAMP,
    created_at           TIMESTAMP NOT NULL DEFAULT NOW()
);

-- -------------------------------------------------------

CREATE TABLE orders (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    customer_id         UUID NOT NULL REFERENCES customers(id),
    restaurant_id       UUID NOT NULL REFERENCES restaurants(id),
    rider_id            UUID REFERENCES riders(id),
    status              VARCHAR(20) NOT NULL DEFAULT 'PLACED'
                            CHECK (status IN ('PLACED','ACCEPTED','READY','PICKED_UP','DELIVERED','CANCELLED')),
    total               NUMERIC(10,2) NOT NULL CHECK (total > 0),
    delivery_latitude   DOUBLE PRECISION NOT NULL,
    delivery_longitude  DOUBLE PRECISION NOT NULL,
    idempotency_key     VARCHAR(255),
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_orders_idempotency ON orders(customer_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;
CREATE INDEX idx_orders_customer    ON orders(customer_id);
CREATE INDEX idx_orders_restaurant  ON orders(restaurant_id);
CREATE INDEX idx_orders_rider       ON orders(rider_id);
CREATE INDEX idx_orders_status      ON orders(status);

-- -------------------------------------------------------

CREATE TABLE order_items (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id    UUID NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    name        VARCHAR(150) NOT NULL,
    quantity    INT NOT NULL CHECK (quantity > 0),
    unit_price  NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0)
);

CREATE INDEX idx_order_items_order ON order_items(order_id);

-- -------------------------------------------------------

CREATE TABLE payments (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id              UUID NOT NULL UNIQUE REFERENCES orders(id),
    amount                NUMERIC(10,2) NOT NULL,
    payment_status        VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                              CHECK (payment_status IN ('PENDING','SUCCEEDED','FAILED')),
    transaction_reference VARCHAR(255),
    created_at            TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_payments_order ON payments(order_id);

-- -------------------------------------------------------

CREATE TABLE webhook_events (
    id                UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_id          VARCHAR(255) NOT NULL UNIQUE,
    event_type        VARCHAR(100) NOT NULL,
    processing_status VARCHAR(20)  NOT NULL DEFAULT 'PROCESSED'
                          CHECK (processing_status IN ('PROCESSED','FAILED')),
    processed_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_webhook_event_id ON webhook_events(event_id);

-- -------------------------------------------------------

CREATE TABLE rider_offers (
    id           UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id     UUID NOT NULL REFERENCES orders(id),
    rider_id     UUID NOT NULL REFERENCES riders(id),
    offer_status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                     CHECK (offer_status IN ('PENDING','ACCEPTED','DECLINED','EXPIRED')),
    expires_at   TIMESTAMP NOT NULL,
    created_at   TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_rider_offers_order  ON rider_offers(order_id);
CREATE INDEX idx_rider_offers_rider  ON rider_offers(rider_id);
CREATE INDEX idx_rider_offers_status ON rider_offers(offer_status);

-- Only one PENDING offer per order at a time
CREATE UNIQUE INDEX idx_rider_offers_one_pending
    ON rider_offers(order_id)
    WHERE offer_status = 'PENDING';

-- -------------------------------------------------------

CREATE TABLE rider_assignments (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id    UUID NOT NULL UNIQUE REFERENCES orders(id),
    rider_id    UUID NOT NULL REFERENCES riders(id),
    assigned_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_rider_assignments_rider ON rider_assignments(rider_id);
