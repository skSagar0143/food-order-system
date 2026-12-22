CREATE TABLE oauth_login_codes (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 code_hash VARCHAR(128) NOT NULL,
 used BOOLEAN NOT NULL DEFAULT FALSE,
 expires_at TIMESTAMP(6) NOT NULL,
 created_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY(id),
 CONSTRAINT uk_oauth_login_code_hash UNIQUE(code_hash),
 CONSTRAINT fk_oauth_login_code_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_oauth_login_code_user (user_id),
 INDEX idx_oauth_login_code_expiry (expires_at)
) ENGINE=InnoDB;