-- =====================================================================
-- Bakery Shop Management - PostgreSQL schema (Database tier)
-- Run order: schema.sql, then seed.sql
-- WARNING: this script DROPS and recreates all tables.
-- =====================================================================
CREATE EXTENSION IF NOT EXISTS pgcrypto;   -- crypt() / gen_salt() for password hashes

DROP TABLE IF EXISTS order_items     CASCADE;
DROP TABLE IF EXISTS orders          CASCADE;
DROP TABLE IF EXISTS cake_ingredients CASCADE;
DROP TABLE IF EXISTS ingredients     CASCADE;
DROP TABLE IF EXISTS cakes           CASCADE;
DROP TABLE IF EXISTS categories      CASCADE;
DROP TABLE IF EXISTS users           CASCADE;

CREATE TABLE categories (
    category_id SERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE cakes (
    cake_id     SERIAL PRIMARY KEY,
    code        VARCHAR(10) NOT NULL UNIQUE,         -- shop code, e.g. M101
    name        VARCHAR(100) NOT NULL,
    category_id INT NOT NULL REFERENCES categories(category_id),
    price       NUMERIC(10,2) NOT NULL CHECK (price >= 0),   -- VND
    stock_qty   INT NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    description TEXT,
    image_path  VARCHAR(255)
);

CREATE TABLE ingredients (
    ingredient_id SERIAL PRIMARY KEY,
    name          VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE cake_ingredients (
    cake_id       INT NOT NULL REFERENCES cakes(cake_id) ON DELETE CASCADE,
    ingredient_id INT NOT NULL REFERENCES ingredients(ingredient_id),
    PRIMARY KEY (cake_id, ingredient_id)
);

-- One table for both account types (matches dto.User / Customer / Cashier).
-- password_hash is NULL for profile-only customers who cannot log in.
CREATE TABLE users (
    user_id        SERIAL PRIMARY KEY,
    username       VARCHAR(50) NOT NULL UNIQUE,
    password_hash  VARCHAR(100),
    role           VARCHAR(10) NOT NULL CHECK (role IN ('CUSTOMER', 'CASHIER')),
    full_name      VARCHAR(100) NOT NULL,
    phone          VARCHAR(20) UNIQUE,
    loyalty_points INT NOT NULL DEFAULT 0,      -- customers only
    shift          VARCHAR(30)                  -- cashiers only
);

CREATE TABLE orders (
    order_id     SERIAL PRIMARY KEY,
    customer_id  INT NOT NULL REFERENCES users(user_id),
    cashier_id   INT REFERENCES users(user_id),
    order_date   TIMESTAMP NOT NULL DEFAULT NOW(),
    total_amount NUMERIC(12,2) NOT NULL DEFAULT 0 CHECK (total_amount >= 0),
    status       VARCHAR(10) NOT NULL DEFAULT 'PENDING'
                 CHECK (status IN ('PENDING', 'CONFIRMED', 'PAID', 'CANCELLED')),
    confirmed_at TIMESTAMP,
    paid_at      TIMESTAMP                      -- used for the daily revenue
);

CREATE TABLE order_items (
    order_id   INT NOT NULL REFERENCES orders(order_id) ON DELETE CASCADE,
    cake_id    INT NOT NULL REFERENCES cakes(cake_id),
    quantity   INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(10,2) NOT NULL CHECK (unit_price >= 0),   -- price when ordered
    PRIMARY KEY (order_id, cake_id)
);

CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status   ON orders(status);
CREATE INDEX idx_orders_paid_at  ON orders(paid_at);
ALTER TABLE users ADD COLUMN IF NOT EXISTS email VARCHAR(100);