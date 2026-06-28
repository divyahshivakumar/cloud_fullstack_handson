-- ─────────────────────────────────────────────────────────────
-- V1__initial_schema.sql   (Flyway migration — prod)
-- ─────────────────────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS members (
    id            VARCHAR(36)  NOT NULL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name    VARCHAR(100),
    last_name     VARCHAR(100),
    phone         VARCHAR(30),
    type          VARCHAR(20)  NOT NULL DEFAULT 'REGISTERED',
    line1         VARCHAR(255),
    line2         VARCHAR(255),
    city          VARCHAR(100),
    state         VARCHAR(100),
    postal_code   VARCHAR(20),
    country       VARCHAR(100),
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS member_roles (
    member_id VARCHAR(36)  NOT NULL,
    role      VARCHAR(50)  NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS member_entitlements (
    member_id   VARCHAR(36) NOT NULL,
    entitlement VARCHAR(100) NOT NULL,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS wallets (
    id          VARCHAR(36)    NOT NULL PRIMARY KEY,
    member_id   VARCHAR(36)    NOT NULL UNIQUE,
    balance     DECIMAL(19,4)  NOT NULL DEFAULT 0,
    currency    VARCHAR(10)    NOT NULL DEFAULT 'USD',
    gift_points INT            NOT NULL DEFAULT 0,
    FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS stores (
    id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    currency    VARCHAR(10)  NOT NULL DEFAULT 'USD',
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS store_policies (
    id                   VARCHAR(36) NOT NULL PRIMARY KEY,
    store_id             VARCHAR(36) NOT NULL UNIQUE,
    return_window_days   INT,
    allow_guest_checkout BOOLEAN,
    tax_included         BOOLEAN,
    shipping_policy      TEXT,
    FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS catalogs (
    id                VARCHAR(36)  NOT NULL PRIMARY KEY,
    store_id          VARCHAR(36)  NOT NULL,
    name              VARCHAR(255) NOT NULL,
    description       TEXT,
    entitlement_group VARCHAR(100),
    created_at        TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (store_id) REFERENCES stores(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS products (
    id                  VARCHAR(36)   NOT NULL PRIMARY KEY,
    catalog_id          VARCHAR(36)   NOT NULL,
    name                VARCHAR(255)  NOT NULL,
    description         TEXT,
    brand               VARCHAR(100),
    category            VARCHAR(100),
    price_amount        DECIMAL(19,4),
    price_currency      VARCHAR(10),
    sale_price_amount   DECIMAL(19,4),
    sale_price_currency VARCHAR(10),
    on_sale             BOOLEAN       DEFAULT FALSE,
    stock_quantity      INT           DEFAULT 0,
    FOREIGN KEY (catalog_id) REFERENCES catalogs(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS product_images (
    product_id VARCHAR(36)  NOT NULL,
    image_url  VARCHAR(500) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS product_cross_sells (
    product_id          VARCHAR(36) NOT NULL,
    cross_sell_product_id VARCHAR(36) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS product_up_sells (
    product_id        VARCHAR(36) NOT NULL,
    up_sell_product_id VARCHAR(36) NOT NULL,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS carts (
    id               VARCHAR(36)   NOT NULL PRIMARY KEY,
    member_id        VARCHAR(36)   NOT NULL UNIQUE,
    discount_amount  DECIMAL(19,4),
    discount_currency VARCHAR(10),
    applied_coupon   VARCHAR(100),
    redeemed_points  INT
);

CREATE TABLE IF NOT EXISTS cart_items (
    id                 VARCHAR(36)   NOT NULL PRIMARY KEY,
    cart_id            VARCHAR(36)   NOT NULL,
    product_id         VARCHAR(36)   NOT NULL,
    product_name       VARCHAR(255),
    quantity           INT           NOT NULL DEFAULT 1,
    unit_price_amount  DECIMAL(19,4),
    unit_price_currency VARCHAR(10),
    FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id                    VARCHAR(36)   NOT NULL PRIMARY KEY,
    member_id             VARCHAR(36)   NOT NULL,
    status                VARCHAR(30)   NOT NULL DEFAULT 'PENDING',
    ship_line1            VARCHAR(255),
    ship_line2            VARCHAR(255),
    ship_city             VARCHAR(100),
    ship_state            VARCHAR(100),
    ship_postal_code      VARCHAR(20),
    ship_country          VARCHAR(100),
    bill_line1            VARCHAR(255),
    bill_line2            VARCHAR(255),
    bill_city             VARCHAR(100),
    bill_state            VARCHAR(100),
    bill_postal_code      VARCHAR(20),
    bill_country          VARCHAR(100),
    subtotal_amount       DECIMAL(19,4),
    subtotal_currency     VARCHAR(10),
    discount_amount       DECIMAL(19,4),
    discount_currency     VARCHAR(10),
    shipping_cost_amount  DECIMAL(19,4),
    shipping_cost_currency VARCHAR(10),
    total_amount          DECIMAL(19,4),
    total_currency        VARCHAR(10),
    payment_id            VARCHAR(36),
    shipment_id           VARCHAR(36),
    notes                 TEXT,
    cancel_reason         TEXT,
    created_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at            TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id                  VARCHAR(36)   NOT NULL PRIMARY KEY,
    order_id            VARCHAR(36)   NOT NULL,
    product_id          VARCHAR(36),
    product_name        VARCHAR(255),
    quantity            INT           NOT NULL DEFAULT 1,
    unit_price_amount   DECIMAL(19,4),
    unit_price_currency VARCHAR(10),
    line_total_amount   DECIMAL(19,4),
    line_total_currency VARCHAR(10),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS payments (
    id                VARCHAR(36)   NOT NULL PRIMARY KEY,
    order_id          VARCHAR(36)   NOT NULL,
    status            VARCHAR(30)   NOT NULL DEFAULT 'PENDING',
    pay_amount        DECIMAL(19,4),
    pay_currency      VARCHAR(10),
    payment_type      VARCHAR(50),
    gateway_id        VARCHAR(100),
    gateway_reference VARCHAR(255),
    paid_at           TIMESTAMP
);

CREATE TABLE IF NOT EXISTS shipments (
    id                 VARCHAR(36)  NOT NULL PRIMARY KEY,
    order_id           VARCHAR(36)  NOT NULL,
    carrier            VARCHAR(100),
    tracking_number    VARCHAR(100),
    status             VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    estimated_delivery DATE,
    shipped_at         TIMESTAMP,
    is_return          BOOLEAN      DEFAULT FALSE
);

-- Indexes for common query patterns
CREATE INDEX IF NOT EXISTS idx_members_email         ON members(email);
CREATE INDEX IF NOT EXISTS idx_orders_member_id      ON orders(member_id);
CREATE INDEX IF NOT EXISTS idx_orders_status         ON orders(status);
CREATE INDEX IF NOT EXISTS idx_products_catalog      ON products(catalog_id);
CREATE INDEX IF NOT EXISTS idx_products_category     ON products(category);
CREATE INDEX IF NOT EXISTS idx_products_brand        ON products(brand);
CREATE INDEX IF NOT EXISTS idx_carts_member          ON carts(member_id);
CREATE INDEX IF NOT EXISTS idx_payments_order        ON payments(order_id);
CREATE INDEX IF NOT EXISTS idx_shipments_order       ON shipments(order_id);
