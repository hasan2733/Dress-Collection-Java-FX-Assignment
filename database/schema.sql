-- Dress Collection Manager — MySQL schema
-- Run once:  mysql -u root -p < database/schema.sql
-- Then set DB_URL / DB_USER / DB_PASSWORD environment variables (see .env.example).
-- Without DB_PASSWORD the app runs in file-only mode using dress.txt.

CREATE DATABASE IF NOT EXISTS dressdb
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE dressdb;

CREATE TABLE IF NOT EXISTS dress (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(120) NOT NULL,
    type          VARCHAR(40)  NOT NULL,
    size          VARCHAR(20)  NOT NULL,
    color         VARCHAR(20)  NOT NULL,
    price         DECIMAL(10,2) NOT NULL,
    details       VARCHAR(50)  DEFAULT '',
    purchase_date DATE         NOT NULL,
    quantity      INT          NOT NULL DEFAULT 0,
    discount_code VARCHAR(60)  NOT NULL,
    customer_type VARCHAR(20)  NOT NULL,
    boosted       BOOLEAN      NOT NULL DEFAULT FALSE,
    image_path    VARCHAR(1024) DEFAULT '',
    PRIMARY KEY (id),
    UNIQUE KEY uq_dress_discount_code (discount_code),
    CONSTRAINT chk_dress_price    CHECK (price >= 500 AND price <= 5000),
    CONSTRAINT chk_dress_quantity CHECK (quantity >= 0 AND quantity <= 500)
) ENGINE = InnoDB;
