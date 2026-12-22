CREATE TABLE users (
 id VARCHAR(36) NOT NULL,
 email VARCHAR(254) NOT NULL,
 username VARCHAR(80) NOT NULL,
 password_hash VARCHAR(100) NOT NULL,
 full_name VARCHAR(160) NOT NULL,
 phone_number VARCHAR(30),
 profile_picture_url VARCHAR(1000),
 status VARCHAR(32) NOT NULL,
 role VARCHAR(32) NOT NULL,
 email_verified BOOLEAN NOT NULL DEFAULT FALSE,
 mfa_enabled BOOLEAN NOT NULL DEFAULT FALSE,
 mfa_secret VARCHAR(512),
 password_reset_token VARCHAR(128),
 password_reset_expiry TIMESTAMP(6),
 last_login_at TIMESTAMP(6),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 deleted_at TIMESTAMP(6),
 CONSTRAINT pk_users PRIMARY KEY (id),
 CONSTRAINT uk_users_email UNIQUE (email),
 CONSTRAINT uk_users_username UNIQUE (username)
) ENGINE=InnoDB;
CREATE INDEX idx_users_status ON users(status);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_deleted_at ON users(deleted_at);
