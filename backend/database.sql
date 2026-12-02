-- =====================================================================
--  FreshCart — Fruit Shop Management System
--  Complete MySQL setup script (schema + seed data) — from scratch.
--
--  Usage:
--    mysql -u root -p < database.sql
--
--  Matches the Spring Boot backend (com.fruitshop) entities exactly.
--  Demo logins after import:  admin / admin123   ·   customer / user123
--  Currency: INR (₹)   ·   Quantities: kilograms
-- =====================================================================

DROP DATABASE IF EXISTS fruit_shop;
CREATE DATABASE fruit_shop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fruit_shop;

SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
--  Authentication & users
-- ---------------------------------------------------------------------
CREATE TABLE roles (
  id   BIGINT       NOT NULL AUTO_INCREMENT,
  name VARCHAR(30)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_roles_name (name)
) ENGINE=InnoDB;

CREATE TABLE users (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  full_name     VARCHAR(100) NOT NULL,
  username      VARCHAR(20)  NOT NULL,
  email         VARCHAR(120) NOT NULL,
  mobile        VARCHAR(15)  DEFAULT NULL,
  password      VARCHAR(255) NOT NULL,
  active        BIT(1)       NOT NULL DEFAULT b'0',
  blocked       BIT(1)       NOT NULL DEFAULT b'0',
  created_at    DATETIME(6)  NOT NULL,
  updated_at    DATETIME(6)  DEFAULT NULL,
  last_login_at DATETIME(6)  DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB;

CREATE TABLE user_roles (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (user_id, role_id),
  CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
  CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Catalog
-- ---------------------------------------------------------------------
CREATE TABLE categories (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  name        VARCHAR(80)  NOT NULL,
  description VARCHAR(400) DEFAULT NULL,
  image_url   VARCHAR(255) DEFAULT NULL,
  active      BIT(1)       NOT NULL DEFAULT b'1',
  created_at  DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_categories_name (name)
) ENGINE=InnoDB;

CREATE TABLE fruits (
  id                 BIGINT        NOT NULL AUTO_INCREMENT,
  name               VARCHAR(120)  NOT NULL,
  description        VARCHAR(2000) DEFAULT NULL,
  category_id        BIGINT        DEFAULT NULL,
  price_per_kg       DECIMAL(10,2) NOT NULL,
  available_quantity DECIMAL(10,2) NOT NULL,
  stock_quantity     DECIMAL(10,2) NOT NULL,
  origin_country     VARCHAR(80)   DEFAULT NULL,
  nutritional_info   VARCHAR(2000) DEFAULT NULL,
  expiry_date        DATE          DEFAULT NULL,
  active             BIT(1)        NOT NULL DEFAULT b'1',
  featured           BIT(1)        NOT NULL DEFAULT b'0',
  seasonal           BIT(1)        NOT NULL DEFAULT b'0',
  best_seller        BIT(1)        NOT NULL DEFAULT b'0',
  avg_rating         DOUBLE        NOT NULL DEFAULT 0,
  review_count       INT           NOT NULL DEFAULT 0,
  sold_count         BIGINT        NOT NULL DEFAULT 0,
  created_at         DATETIME(6)   NOT NULL,
  updated_at         DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_fruits_category (category_id),
  CONSTRAINT fk_fruits_category FOREIGN KEY (category_id) REFERENCES categories (id)
) ENGINE=InnoDB;

CREATE TABLE fruit_images (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  fruit_id      BIGINT       NOT NULL,
  image_url     VARCHAR(500) NOT NULL,
  primary_image BIT(1)       NOT NULL DEFAULT b'0',
  PRIMARY KEY (id),
  KEY idx_fruit_images_fruit (fruit_id),
  CONSTRAINT fk_fruit_images_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id)
) ENGINE=InnoDB;

CREATE TABLE inventory (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  fruit_id      BIGINT        NOT NULL,
  type          VARCHAR(12)   NOT NULL,
  quantity      DECIMAL(10,2) NOT NULL,
  balance_after DECIMAL(10,2) NOT NULL,
  note          VARCHAR(300)  DEFAULT NULL,
  created_by    VARCHAR(255)  DEFAULT NULL,
  created_at    DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  KEY idx_inventory_fruit (fruit_id),
  CONSTRAINT fk_inventory_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id),
  CONSTRAINT chk_inventory_type CHECK (type IN ('IN','OUT','ADJUSTMENT'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Customer activity
-- ---------------------------------------------------------------------
CREATE TABLE addresses (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  user_id         BIGINT       NOT NULL,
  label           VARCHAR(40)  DEFAULT NULL,
  full_name       VARCHAR(100) NOT NULL,
  mobile          VARCHAR(15)  NOT NULL,
  line1           VARCHAR(200) NOT NULL,
  line2           VARCHAR(200) DEFAULT NULL,
  city            VARCHAR(80)  NOT NULL,
  state           VARCHAR(80)  NOT NULL,
  pincode         VARCHAR(10)  NOT NULL,
  country         VARCHAR(80)  NOT NULL DEFAULT 'India',
  default_address BIT(1)       NOT NULL DEFAULT b'0',
  created_at      DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  KEY idx_addresses_user (user_id),
  CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE cart (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  user_id         BIGINT        NOT NULL,
  fruit_id        BIGINT        NOT NULL,
  quantity_kg     DECIMAL(10,2) NOT NULL,
  saved_for_later BIT(1)        NOT NULL DEFAULT b'0',
  created_at      DATETIME(6)   NOT NULL,
  updated_at      DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_cart_user_fruit (user_id, fruit_id),
  KEY idx_cart_fruit (fruit_id),
  CONSTRAINT fk_cart_user  FOREIGN KEY (user_id)  REFERENCES users (id),
  CONSTRAINT fk_cart_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id)
) ENGINE=InnoDB;

CREATE TABLE wishlist (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  user_id    BIGINT      NOT NULL,
  fruit_id   BIGINT      NOT NULL,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_wishlist_user_fruit (user_id, fruit_id),
  KEY idx_wishlist_fruit (fruit_id),
  CONSTRAINT fk_wishlist_user  FOREIGN KEY (user_id)  REFERENCES users (id),
  CONSTRAINT fk_wishlist_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Coupons, orders & payments
-- ---------------------------------------------------------------------
CREATE TABLE coupons (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  code             VARCHAR(40)   NOT NULL,
  description      VARCHAR(200)  DEFAULT NULL,
  discount_type    VARCHAR(10)   NOT NULL,
  discount_value   DECIMAL(10,2) NOT NULL,
  min_order_amount DECIMAL(10,2) DEFAULT 0.00,
  max_discount     DECIMAL(10,2) DEFAULT 0.00,
  valid_from       DATETIME(6)   DEFAULT NULL,
  valid_to         DATETIME(6)   DEFAULT NULL,
  usage_limit      INT           NOT NULL DEFAULT 0,
  used_count       INT           NOT NULL DEFAULT 0,
  active           BIT(1)        NOT NULL DEFAULT b'1',
  seasonal         BIT(1)        NOT NULL DEFAULT b'0',
  created_at       DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_coupons_code (code),
  CONSTRAINT chk_coupons_type CHECK (discount_type IN ('PERCENT','FLAT'))
) ENGINE=InnoDB;

CREATE TABLE orders (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  order_number     VARCHAR(30)   NOT NULL,
  user_id          BIGINT        NOT NULL,
  subtotal         DECIMAL(12,2) NOT NULL,
  discount         DECIMAL(12,2) NOT NULL,
  delivery_fee     DECIMAL(12,2) NOT NULL,
  total_amount     DECIMAL(12,2) NOT NULL,
  coupon_code      VARCHAR(40)   DEFAULT NULL,
  status           VARCHAR(20)   NOT NULL,
  payment_method   VARCHAR(15)   NOT NULL,
  payment_status   VARCHAR(12)   NOT NULL,
  shipping_name    VARCHAR(255)  DEFAULT NULL,
  shipping_mobile  VARCHAR(255)  DEFAULT NULL,
  shipping_line1   VARCHAR(255)  DEFAULT NULL,
  shipping_line2   VARCHAR(255)  DEFAULT NULL,
  shipping_city    VARCHAR(255)  DEFAULT NULL,
  shipping_state   VARCHAR(255)  DEFAULT NULL,
  shipping_pincode VARCHAR(255)  DEFAULT NULL,
  shipping_country VARCHAR(255)  DEFAULT NULL,
  admin_note       VARCHAR(400)  DEFAULT NULL,
  placed_at        DATETIME(6)   NOT NULL,
  updated_at       DATETIME(6)   DEFAULT NULL,
  delivered_at     DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_orders_number (order_number),
  KEY idx_orders_user (user_id),
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id),
  CONSTRAINT chk_orders_method CHECK (payment_method IN ('COD','RAZORPAY','CARD','UPI','NETBANKING')),
  CONSTRAINT chk_orders_pay_status CHECK (payment_status IN ('PENDING','PAID','FAILED','REFUNDED')),
  CONSTRAINT chk_orders_status CHECK (status IN
      ('PENDING','CONFIRMED','PROCESSING','SHIPPED','OUT_FOR_DELIVERY','DELIVERED','CANCELLED','RETURNED'))
) ENGINE=InnoDB;

CREATE TABLE order_items (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  order_id     BIGINT        NOT NULL,
  fruit_id     BIGINT        DEFAULT NULL,
  fruit_name   VARCHAR(120)  NOT NULL,
  price_per_kg DECIMAL(10,2) NOT NULL,
  quantity_kg  DECIMAL(10,2) NOT NULL,
  line_total   DECIMAL(12,2) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_order_items_order (order_id),
  KEY idx_order_items_fruit (fruit_id),
  CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id),
  CONSTRAINT fk_order_items_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id)
) ENGINE=InnoDB;

-- Note: payments references orders/users by id (no DB-level FK, mirrors the entity).
CREATE TABLE payments (
  id                  BIGINT        NOT NULL AUTO_INCREMENT,
  order_id            BIGINT        DEFAULT NULL,
  user_id             BIGINT        NOT NULL,
  user_email          VARCHAR(255)  DEFAULT NULL,
  method              VARCHAR(15)   NOT NULL,
  status              VARCHAR(12)   NOT NULL,
  amount              DECIMAL(12,2) NOT NULL,
  currency            VARCHAR(10)   DEFAULT 'INR',
  razorpay_order_id   VARCHAR(255)  DEFAULT NULL,
  razorpay_payment_id VARCHAR(255)  DEFAULT NULL,
  razorpay_signature  VARCHAR(255)  DEFAULT NULL,
  created_at          DATETIME(6)   NOT NULL,
  paid_at             DATETIME(6)   DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_payments_order (order_id),
  KEY idx_payments_user (user_id),
  CONSTRAINT chk_payments_method CHECK (method IN ('COD','RAZORPAY','CARD','UPI','NETBANKING')),
  CONSTRAINT chk_payments_status CHECK (status IN ('PENDING','PAID','FAILED','REFUNDED'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
--  Reviews, notifications, reports, audit, OTP
-- ---------------------------------------------------------------------
CREATE TABLE reviews (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  fruit_id   BIGINT        NOT NULL,
  user_id    BIGINT        NOT NULL,
  user_name  VARCHAR(100)  NOT NULL,
  rating     INT           NOT NULL,
  comment    VARCHAR(1000) DEFAULT NULL,
  approved   BIT(1)        NOT NULL DEFAULT b'1',
  created_at DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_reviews_user_fruit (user_id, fruit_id),
  KEY idx_reviews_fruit (fruit_id),
  CONSTRAINT fk_reviews_fruit FOREIGN KEY (fruit_id) REFERENCES fruits (id),
  CONSTRAINT fk_reviews_user  FOREIGN KEY (user_id)  REFERENCES users (id)
) ENGINE=InnoDB;

CREATE TABLE notifications (
  id         BIGINT        NOT NULL AUTO_INCREMENT,
  user_id    BIGINT        DEFAULT NULL,
  title      VARCHAR(150)  NOT NULL,
  message    VARCHAR(1000) NOT NULL,
  type       VARCHAR(12)   NOT NULL,
  read_flag  BIT(1)        NOT NULL DEFAULT b'0',
  created_at DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  KEY idx_notifications_user (user_id),
  CONSTRAINT chk_notifications_type CHECK (type IN ('INFO','ORDER','PROMO','SYSTEM'))
) ENGINE=InnoDB;

CREATE TABLE sales_reports (
  id                  BIGINT        NOT NULL AUTO_INCREMENT,
  report_date         DATE          NOT NULL,
  period_type         VARCHAR(12)   NOT NULL,
  total_orders        BIGINT        NOT NULL DEFAULT 0,
  total_revenue       DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  total_items_sold_kg DECIMAL(12,2) NOT NULL DEFAULT 0.00,
  generated_at        DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT chk_sales_reports_period CHECK (period_type IN ('DAILY','WEEKLY','MONTHLY'))
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  username    VARCHAR(255)  DEFAULT NULL,
  action      VARCHAR(80)   NOT NULL,
  entity_type VARCHAR(255)  DEFAULT NULL,
  entity_id   VARCHAR(255)  DEFAULT NULL,
  details     VARCHAR(1000) DEFAULT NULL,
  ip_address  VARCHAR(255)  DEFAULT NULL,
  created_at  DATETIME(6)   NOT NULL,
  PRIMARY KEY (id),
  KEY idx_audit_logs_user (username)
) ENGINE=InnoDB;

CREATE TABLE otp_verifications (
  id                    BIGINT      NOT NULL AUTO_INCREMENT,
  email                 VARCHAR(120) NOT NULL,
  otp                   VARCHAR(6)   NOT NULL,
  purpose               VARCHAR(20)  NOT NULL,
  pending_full_name     VARCHAR(255) DEFAULT NULL,
  pending_username      VARCHAR(255) DEFAULT NULL,
  pending_mobile        VARCHAR(255) DEFAULT NULL,
  pending_password_hash VARCHAR(255) DEFAULT NULL,
  expires_at            DATETIME(6)  NOT NULL,
  attempts              INT          NOT NULL DEFAULT 0,
  created_at            DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_otp_email_purpose (email, purpose),
  CONSTRAINT chk_otp_purpose CHECK (purpose IN ('REGISTRATION','PASSWORD_RESET'))
) ENGINE=InnoDB;

CREATE TABLE password_reset_tokens (
  id         BIGINT       NOT NULL AUTO_INCREMENT,
  email      VARCHAR(120) NOT NULL,
  token      VARCHAR(100) NOT NULL,
  expires_at DATETIME(6)  NOT NULL,
  used       BIT(1)       NOT NULL DEFAULT b'0',
  created_at DATETIME(6)  NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_reset_token (token)
) ENGINE=InnoDB;

-- =====================================================================
--  SEED DATA
--  (The backend also auto-seeds on first run; these rows match it so the
--   app's seeder simply skips them. Passwords are real BCrypt hashes.)
-- =====================================================================

-- Roles
INSERT INTO roles (id, name) VALUES (1, 'ADMIN'), (2, 'USER');

-- Users —  admin/admin123 , customer/user123
INSERT INTO users (id, full_name, username, email, mobile, password, active, blocked, created_at) VALUES
  (1, 'Shop Admin', 'admin', 'admin@fruitshop.com', '+91-9000000001',
      '$2a$10$Ezh72mHL0MN.4JdDsgY1BO5uYzMIXFejnrcT/azmhevMfSuyidwzO', b'1', b'0', NOW(6)),
  (2, 'Demo Customer', 'customer', 'user@fruitshop.com', '+91-9000000002',
      '$2a$10$2s/hkZIrZfn4QMB6fDRHjur0Wi1NgKGV6wAZyiP4OHRNjqEbf1O9a', b'1', b'0', NOW(6));

-- admin -> ADMIN + USER ; customer -> USER
INSERT INTO user_roles (user_id, role_id) VALUES (1, 1), (1, 2), (2, 2);

-- Categories
INSERT INTO categories (id, name, description, active, created_at) VALUES
  (1, 'Citrus',       'Zesty, vitamin-C rich citrus fruits',  b'1', NOW(6)),
  (2, 'Berries',      'Sweet and antioxidant-packed berries', b'1', NOW(6)),
  (3, 'Tropical',     'Exotic fruits from tropical climates', b'1', NOW(6)),
  (4, 'Melons',       'Refreshing, juicy melons',             b'1', NOW(6)),
  (5, 'Pome & Stone', 'Apples, pears, peaches and more',      b'1', NOW(6));

-- Fruits  (price in ₹/kg, quantities in kg)
INSERT INTO fruits
  (id, name, description, category_id, price_per_kg, available_quantity, stock_quantity,
   origin_country, featured, best_seller, seasonal, active, avg_rating, review_count, sold_count, created_at) VALUES
  (1,  'Red Apples',       'Crisp and sweet hand-picked red apples.',                 5, 120.00, 120, 120, 'India',  b'1', b'1', b'0', b'1', 0, 0, 0, NOW(6)),
  (2,  'Bananas',          'Naturally ripened Cavendish bananas, rich in potassium.', 3,  60.00,  90,  90, 'India',  b'1', b'0', b'1', b'1', 0, 0, 0, NOW(6)),
  (3,  'Navel Oranges',    'Juicy seedless oranges packed with vitamin C.',           1,  90.00,  95,  95, 'India',  b'0', b'1', b'0', b'1', 0, 0, 0, NOW(6)),
  (4,  'Strawberries',     'Fresh, fragrant strawberries from local farms.',          2, 250.00,  40,  40, 'India',  b'1', b'0', b'1', b'1', 0, 0, 0, NOW(6)),
  (5,  'Green Grapes',     'Sweet seedless green grapes.',                            2, 110.00,  60,  60, 'India',  b'0', b'0', b'0', b'1', 0, 0, 0, NOW(6)),
  (6,  'Alphonso Mangoes', 'The king of fruits, rich and aromatic.',                  3, 300.00,  35,  35, 'India',  b'1', b'1', b'1', b'1', 0, 0, 0, NOW(6)),
  (7,  'Pineapple',        'Golden sweet pineapple, ready to eat.',                   3,  80.00,  25,  25, 'India',  b'0', b'0', b'0', b'1', 0, 0, 0, NOW(6)),
  (8,  'Watermelon',       'Refreshing seedless watermelon.',                         4,  40.00,  18,  18, 'India',  b'0', b'1', b'0', b'1', 0, 0, 0, NOW(6)),
  (9,  'Blueberries',      'Antioxidant-rich plump blueberries.',                     2, 400.00,   8,   8, 'USA',    b'1', b'0', b'0', b'1', 0, 0, 0, NOW(6)),
  (10, 'Lemons',           'Tart and zesty lemons.',                                  1,  70.00,  70,  70, 'India',  b'0', b'0', b'0', b'1', 0, 0, 0, NOW(6)),
  (11, 'Peaches',          'Soft, juicy summer peaches.',                             5, 180.00,  30,  30, 'India',  b'0', b'0', b'1', b'1', 0, 0, 0, NOW(6)),
  (12, 'Avocado',          'Creamy Hass avocados.',                                   3, 150.00,   6,   6, 'Mexico', b'1', b'0', b'0', b'1', 0, 0, 0, NOW(6));

-- Primary image per fruit
INSERT INTO fruit_images (fruit_id, image_url, primary_image) VALUES
  (1,  'https://images.unsplash.com/photo-1568702846914-96b305d2aaeb?w=600&q=80', b'1'),
  (2,  'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=600&q=80', b'1'),
  (3,  'https://images.unsplash.com/photo-1547514701-42782101795e?w=600&q=80', b'1'),
  (4,  'https://images.unsplash.com/photo-1464965911861-746a04b4bca6?w=600&q=80', b'1'),
  (5,  'https://images.unsplash.com/photo-1599819177626-b50f0d7d2b4d?w=600&q=80', b'1'),
  (6,  'https://images.unsplash.com/photo-1605027990121-cbae9e0642df?w=600&q=80', b'1'),
  (7,  'https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=600&q=80', b'1'),
  (8,  'https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=600&q=80', b'1'),
  (9,  'https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=600&q=80', b'1'),
  (10, 'https://images.unsplash.com/photo-1590502593747-42a996133562?w=600&q=80', b'1'),
  (11, 'https://images.unsplash.com/photo-1629828874514-c1e5103f3f0d?w=600&q=80', b'1'),
  (12, 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=600&q=80', b'1');

-- Coupons
INSERT INTO coupons
  (id, code, description, discount_type, discount_value, min_order_amount, max_discount,
   valid_from, valid_to, usage_limit, used_count, active, seasonal, created_at) VALUES
  (1, 'FRESH10',   '10% off your order (max ₹100)',     'PERCENT', 10.00, 199.00, 100.00,
      NOW(6) - INTERVAL 1 DAY, NOW(6) + INTERVAL 1 YEAR, 0, 0, b'1', b'0', NOW(6)),
  (2, 'WELCOME50', 'Flat ₹50 off on orders above ₹299', 'FLAT',    50.00, 299.00,   0.00,
      NOW(6) - INTERVAL 1 DAY, NOW(6) + INTERVAL 1 YEAR, 0, 0, b'1', b'0', NOW(6));

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
--  Done. Verify:
--    USE fruit_shop; SELECT username, email FROM users; SELECT name FROM fruits;
-- =====================================================================
