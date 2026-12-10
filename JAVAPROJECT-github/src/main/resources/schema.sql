CREATE DATABASE IF NOT EXISTS alom_shop;
USE alom_shop;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name     VARCHAR(100) NOT NULL,
    email         VARCHAR(120) NOT NULL UNIQUE,
    phone         VARCHAR(15),
    password_hash VARCHAR(100) NOT NULL,
    role          ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(60) NOT NULL UNIQUE,
    gst_rate  DECIMAL(4,2) NOT NULL DEFAULT 18.00
);

CREATE TABLE products (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    brand       VARCHAR(60),
    description TEXT,
    category_id INT NOT NULL,
    price       DECIMAL(12,2) NOT NULL CHECK (price >= 0),
    stock       INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    active      BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE orders (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    subtotal    DECIMAL(12,2) NOT NULL,
    gst_amount  DECIMAL(12,2) NOT NULL,
    total       DECIMAL(12,2) NOT NULL,
    status      ENUM('PLACED','CONFIRMED','SHIPPED','DELIVERED','CANCELLED')
                NOT NULL DEFAULT 'PLACED',
    placed_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id    BIGINT NOT NULL,
    product_id  BIGINT NOT NULL,
    quantity    INT NOT NULL CHECK (quantity > 0),
    unit_price  DECIMAL(12,2) NOT NULL,
    gst_rate    DECIMAL(4,2) NOT NULL,
    FOREIGN KEY (order_id)   REFERENCES orders(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE bulk_quotes (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    contact_name  VARCHAR(100) NOT NULL,
    organisation  VARCHAR(150),
    phone         VARCHAR(15) NOT NULL,
    email         VARCHAR(120) NOT NULL,
    requirement   TEXT NOT NULL,
    status        ENUM('OPEN','QUOTED','CLOSED') NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE support_tickets (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT NOT NULL,
    subject      VARCHAR(150) NOT NULL,
    description  TEXT NOT NULL,
    status       ENUM('OPEN','IN_PROGRESS','RESOLVED') NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

INSERT INTO categories (name, gst_rate) VALUES
  ('Laptop', 18.00), ('Desktop', 18.00), ('Interactive Panel', 18.00),
  ('Camera', 18.00), ('Mouse', 18.00), ('Networking', 18.00);
