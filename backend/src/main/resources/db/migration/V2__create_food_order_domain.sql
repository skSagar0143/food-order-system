-- Relational replacements for the MongoDB documents used by the source services.
CREATE TABLE restaurants (
 id VARCHAR(64) NOT NULL,
 owner_user_id VARCHAR(36) NOT NULL,
 name VARCHAR(180) NOT NULL,
 description TEXT,
 address_text VARCHAR(1000),
 latitude DECIMAL(10,7),
 longitude DECIMAL(10,7),
 image_url VARCHAR(1000),
 image_public_id VARCHAR(255),
 status VARCHAR(24) NOT NULL DEFAULT 'CLOSED',
 gst_no VARCHAR(32),
 fssai_no VARCHAR(32),
 rating DECIMAL(3,2) NOT NULL DEFAULT 0,
 total_ratings INT NOT NULL DEFAULT 0,
 discount VARCHAR(100),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_restaurant_owner FOREIGN KEY (owner_user_id) REFERENCES users(id),
 INDEX idx_restaurant_owner (owner_user_id),
 INDEX idx_restaurant_status (status)
) ENGINE=InnoDB;

CREATE TABLE menu_items (
 id VARCHAR(64) NOT NULL,
 restaurant_id VARCHAR(64) NOT NULL,
 name VARCHAR(180) NOT NULL,
 description TEXT,
 price DECIMAL(12,2) NOT NULL,
 category VARCHAR(100),
 image_url VARCHAR(1000),
 image_public_id VARCHAR(255),
 is_available BOOLEAN NOT NULL DEFAULT TRUE,
 is_veg BOOLEAN NOT NULL DEFAULT FALSE,
 rating DECIMAL(3,2) NOT NULL DEFAULT 0,
 total_ratings INT NOT NULL DEFAULT 0,
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_menu_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id) ON DELETE CASCADE,
 INDEX idx_menu_restaurant (restaurant_id),
 INDEX idx_menu_category (category),
 INDEX idx_menu_available (is_available)
) ENGINE=InnoDB;

CREATE TABLE user_addresses (
 id BIGINT NOT NULL AUTO_INCREMENT,
 user_id VARCHAR(36) NOT NULL,
 label VARCHAR(60),
 recipient_name VARCHAR(160),
 phone_number VARCHAR(30),
 address_line VARCHAR(1000) NOT NULL,
 city VARCHAR(100),
 state VARCHAR(100),
 postal_code VARCHAR(16),
 latitude DECIMAL(10,7),
 longitude DECIMAL(10,7),
 is_default BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_address_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_address_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE carts (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 restaurant_id VARCHAR(64),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_cart_user UNIQUE (user_id),
 CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
 CONSTRAINT fk_cart_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
 INDEX idx_cart_restaurant (restaurant_id)
) ENGINE=InnoDB;

CREATE TABLE cart_items (
 id BIGINT NOT NULL AUTO_INCREMENT,
 cart_id VARCHAR(36) NOT NULL,
 menu_item_id VARCHAR(64) NOT NULL,
 item_name VARCHAR(180) NOT NULL,
 quantity INT NOT NULL,
 unit_price DECIMAL(12,2) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_cart_item_cart FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE CASCADE,
 CONSTRAINT fk_cart_item_menu FOREIGN KEY (menu_item_id) REFERENCES menu_items(id),
 CONSTRAINT uk_cart_item UNIQUE (cart_id, menu_item_id)
) ENGINE=InnoDB;

CREATE TABLE orders (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 restaurant_id VARCHAR(64) NOT NULL,
 delivery_address_id BIGINT NOT NULL,
 driver_user_id VARCHAR(36),
 status VARCHAR(40) NOT NULL,
 total_amount DECIMAL(12,2) NOT NULL,
 currency CHAR(3) NOT NULL DEFAULT 'INR',
 food_subtotal DECIMAL(12,2) NOT NULL,
 delivery_fee DECIMAL(12,2) NOT NULL DEFAULT 0,
 gst_amount DECIMAL(12,2) NOT NULL DEFAULT 0,
 notes VARCHAR(1000),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id),
 CONSTRAINT fk_order_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
 CONSTRAINT fk_order_address FOREIGN KEY (delivery_address_id) REFERENCES user_addresses(id),
 CONSTRAINT fk_order_driver FOREIGN KEY (driver_user_id) REFERENCES users(id),
 INDEX idx_order_user_created (user_id, created_at),
 INDEX idx_order_restaurant_status (restaurant_id, status),
 INDEX idx_order_driver (driver_user_id)
) ENGINE=InnoDB;

CREATE TABLE order_items (
 id BIGINT NOT NULL AUTO_INCREMENT,
 order_id VARCHAR(36) NOT NULL,
 menu_item_id VARCHAR(64) NOT NULL,
 item_name VARCHAR(180) NOT NULL,
 quantity INT NOT NULL,
 price_at_purchase DECIMAL(12,2) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
 CONSTRAINT fk_order_item_menu FOREIGN KEY (menu_item_id) REFERENCES menu_items(id),
 INDEX idx_order_item_order (order_id)
) ENGINE=InnoDB;

CREATE TABLE payments (
 id VARCHAR(36) NOT NULL,
 order_id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 amount DECIMAL(12,2) NOT NULL,
 currency CHAR(3) NOT NULL DEFAULT 'INR',
 gateway VARCHAR(32) NOT NULL DEFAULT 'RAZORPAY',
 gateway_order_id VARCHAR(128),
 gateway_payment_id VARCHAR(128),
 gateway_signature VARCHAR(512),
 status VARCHAR(32) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_payment_order UNIQUE (order_id),
 CONSTRAINT uk_payment_gateway_order UNIQUE (gateway_order_id),
 CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id),
 CONSTRAINT fk_payment_user FOREIGN KEY (user_id) REFERENCES users(id),
 INDEX idx_payment_status (status)
) ENGINE=InnoDB;

CREATE TABLE delivery_partners (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 vehicle_type VARCHAR(32),
 kyc_status VARCHAR(32) NOT NULL,
 current_status VARCHAR(32) NOT NULL,
 city_zone VARCHAR(120),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_delivery_partner_user UNIQUE (user_id),
 CONSTRAINT fk_delivery_partner_user FOREIGN KEY (user_id) REFERENCES users(id),
 INDEX idx_delivery_partner_status (current_status, kyc_status)
) ENGINE=InnoDB;

CREATE TABLE delivery_history (
 id VARCHAR(36) NOT NULL,
 driver_id VARCHAR(36) NOT NULL,
 order_id VARCHAR(36) NOT NULL,
 restaurant_id VARCHAR(64) NOT NULL,
 restaurant_name VARCHAR(180),
 pickup_address VARCHAR(1000),
 delivery_address VARCHAR(1000),
 payout_amount DECIMAL(12,2),
 delivery_status VARCHAR(32) NOT NULL,
 customer_rating INT,
 customer_feedback VARCHAR(1000),
 created_at TIMESTAMP(6) NOT NULL,
 completed_at TIMESTAMP(6),
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_delivery_history_order UNIQUE (order_id),
 CONSTRAINT fk_delivery_history_driver FOREIGN KEY (driver_id) REFERENCES users(id),
 CONSTRAINT fk_delivery_history_order FOREIGN KEY (order_id) REFERENCES orders(id),
 CONSTRAINT fk_delivery_history_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
 INDEX idx_delivery_history_driver_completed (driver_id, completed_at)
) ENGINE=InnoDB;

CREATE TABLE driver_earnings (
 id VARCHAR(36) NOT NULL,
 driver_id VARCHAR(36) NOT NULL,
 total_earnings DECIMAL(14,2) NOT NULL DEFAULT 0,
 total_deliveries BIGINT NOT NULL DEFAULT 0,
 active_deliveries BIGINT NOT NULL DEFAULT 0,
 todays_earnings DECIMAL(14,2) NOT NULL DEFAULT 0,
 last_earnings_date DATE,
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_driver_earnings_driver UNIQUE (driver_id),
 CONSTRAINT fk_driver_earnings_user FOREIGN KEY (driver_id) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE refresh_tokens (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 token_hash VARCHAR(128) NOT NULL,
 device_info VARCHAR(512),
 ip_address VARCHAR(64),
 expires_at TIMESTAMP(6) NOT NULL,
 revoked BOOLEAN NOT NULL DEFAULT FALSE,
 created_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT uk_refresh_token_hash UNIQUE (token_hash),
 CONSTRAINT fk_refresh_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_refresh_token_user (user_id)
) ENGINE=InnoDB;

CREATE TABLE mfa_tokens (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 token_hash VARCHAR(128) NOT NULL,
 token_type VARCHAR(32) NOT NULL,
 used BOOLEAN NOT NULL DEFAULT FALSE,
 expires_at TIMESTAMP(6) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 CONSTRAINT fk_mfa_token_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_mfa_user_type (user_id, token_type)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
 id BIGINT NOT NULL AUTO_INCREMENT,
 user_id VARCHAR(36),
 actor_email VARCHAR(254),
 action VARCHAR(100) NOT NULL,
 resource VARCHAR(100),
 resource_id VARCHAR(100),
 ip_address VARCHAR(64),
 user_agent VARCHAR(512),
 status VARCHAR(16) NOT NULL,
 details JSON,
 created_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY (id),
 INDEX idx_audit_user_created (user_id, created_at),
 INDEX idx_audit_resource (resource, resource_id)
) ENGINE=InnoDB;

CREATE TABLE notifications (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 notification_type VARCHAR(32) NOT NULL,
 channel VARCHAR(24) NOT NULL,
 title VARCHAR(180),
 message VARCHAR(2000) NOT NULL,
 status VARCHAR(24) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 delivered_at TIMESTAMP(6),
 PRIMARY KEY (id),
 CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_notification_user_created (user_id, created_at),
 INDEX idx_notification_status (status)
) ENGINE=InnoDB;
