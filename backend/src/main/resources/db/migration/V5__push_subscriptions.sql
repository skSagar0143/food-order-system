CREATE TABLE push_subscriptions (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 token VARCHAR(4096) NOT NULL,
 platform VARCHAR(32) NOT NULL,
 device_name VARCHAR(120),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY(id),
 CONSTRAINT uk_push_subscription_token UNIQUE(token(255)),
 CONSTRAINT fk_push_subscription_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_push_subscription_user(user_id)
) ENGINE=InnoDB;