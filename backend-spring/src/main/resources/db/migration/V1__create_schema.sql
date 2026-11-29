-- ============================================================
-- V1__create_schema.sql
-- Esquema completo de RinconGurumi
-- ============================================================

-- Tipos ENUM como dominios de texto validados por CHECK en cada tabla
-- (compatible con Spring @Enumerated(EnumType.STRING))

-- -------------------------------------------------------
-- users
-- -------------------------------------------------------
CREATE TABLE users (
    id                   BIGSERIAL PRIMARY KEY,
    name                 VARCHAR(120)  NOT NULL,
    email                VARCHAR(150)  NOT NULL,
    password_hash        VARCHAR(255)  NOT NULL,
    role                 VARCHAR(20)   NOT NULL DEFAULT 'CUSTOMER'
                             CONSTRAINT chk_user_role CHECK (role IN ('CUSTOMER','ADMIN')),
    phone                VARCHAR(30),
    default_comuna_code  VARCHAR(20),
    created_at           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE INDEX idx_users_email ON users (email);

-- -------------------------------------------------------
-- box_presets
-- -------------------------------------------------------
CREATE TABLE box_presets (
    code                 VARCHAR(20)   PRIMARY KEY,
    length_cm            DECIMAL(5,2)  NOT NULL,
    width_cm             DECIMAL(5,2)  NOT NULL,
    height_cm            DECIMAL(5,2)  NOT NULL,
    estimated_weight_kg  DECIMAL(5,2)  NOT NULL
);

-- -------------------------------------------------------
-- products
-- -------------------------------------------------------
CREATE TABLE products (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(150)  NOT NULL,
    slug             VARCHAR(170)  NOT NULL,
    tags             TEXT[],
    description      TEXT,
    price_clp        INTEGER       NOT NULL,
    sale_mode        VARCHAR(20)   NOT NULL
                         CONSTRAINT chk_product_sale_mode CHECK (sale_mode IN ('READY_STOCK','CUSTOM_ORDER')),
    stock_quantity   INTEGER       NOT NULL DEFAULT 0,
    allow_backorder  BOOLEAN       NOT NULL DEFAULT TRUE,
    height_cm        INTEGER,
    box_preset_code  VARCHAR(20)   REFERENCES box_presets(code),
    image_url        TEXT          NOT NULL,
    active           BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_products_slug UNIQUE (slug)
);

CREATE INDEX idx_products_sale_mode ON products (sale_mode);
CREATE INDEX idx_products_active    ON products (active);
CREATE INDEX idx_products_tags      ON products USING GIN (tags);

-- -------------------------------------------------------
-- orders
-- -------------------------------------------------------
CREATE TABLE orders (
    id                       BIGSERIAL PRIMARY KEY,
    tracking_code            VARCHAR(25)   NOT NULL,
    user_id                  BIGINT        REFERENCES users(id) ON DELETE SET NULL,
    customer_name            VARCHAR(120)  NOT NULL,
    customer_email           VARCHAR(150)  NOT NULL,
    customer_phone           VARCHAR(30)   NOT NULL,
    order_type               VARCHAR(25)   NOT NULL
                                 CONSTRAINT chk_order_type CHECK (order_type IN ('READY_STOCK','CUSTOM_ORDER','BACKORDER_MODEL')),
    description              VARCHAR(500),
    reference_image_url      TEXT,
    status                   VARCHAR(30)   NOT NULL
                                 CONSTRAINT chk_order_status CHECK (status IN (
                                     'QUOTED','PENDING_INITIAL_PAYMENT','PAID',
                                     'IN_CROCHET','READY_TO_SHIP',
                                     'PENDING_FINAL_PAYMENT','SHIPPED','DELIVERED','CANCELLED'
                                 )),
    subtotal_clp             INTEGER       NOT NULL,
    shipping_cost_clp        INTEGER       NOT NULL DEFAULT 0,
    total_clp                INTEGER       NOT NULL,
    shipping_carrier         VARCHAR(60),
    shipping_service         VARCHAR(80),
    destination_comuna_code  VARCHAR(20),
    destination_address      TEXT,
    created_at               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_orders_tracking_code UNIQUE (tracking_code)
);

CREATE INDEX idx_orders_tracking_code ON orders (tracking_code);
CREATE INDEX idx_orders_user_id       ON orders (user_id);
CREATE INDEX idx_orders_status        ON orders (status);

-- -------------------------------------------------------
-- order_items
-- -------------------------------------------------------
CREATE TABLE order_items (
    id             BIGSERIAL PRIMARY KEY,
    order_id       BIGINT  NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id     BIGINT  REFERENCES products(id) ON DELETE SET NULL,
    quantity       INTEGER NOT NULL,
    unit_price_clp INTEGER NOT NULL
);

CREATE INDEX idx_order_items_order_id ON order_items (order_id);

-- -------------------------------------------------------
-- support_tickets
-- -------------------------------------------------------
CREATE TABLE support_tickets (
    id               BIGSERIAL PRIMARY KEY,
    order_id         BIGINT       REFERENCES orders(id) ON DELETE SET NULL,
    tracking_code    VARCHAR(25),
    contact_email    VARCHAR(150) NOT NULL,
    issue_type       VARCHAR(30)  NOT NULL
                         CONSTRAINT chk_ticket_issue_type CHECK (issue_type IN (
                             'PAYMENT_ERROR','SHIPPING','PRODUCT','OTHER'
                         )),
    status           VARCHAR(20)  NOT NULL DEFAULT 'OPEN'
                         CONSTRAINT chk_ticket_status CHECK (status IN ('OPEN','IN_REVIEW','RESOLVED')),
    customer_message TEXT         NOT NULL,
    admin_response   TEXT,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_support_tickets_order_id ON support_tickets (order_id);
CREATE INDEX idx_support_tickets_status   ON support_tickets (status);
