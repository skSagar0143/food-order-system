CREATE TABLE oauth_connections (
 id VARCHAR(36) NOT NULL,
 user_id VARCHAR(36) NOT NULL,
 provider VARCHAR(32) NOT NULL,
 provider_user_id VARCHAR(160) NOT NULL,
 provider_email VARCHAR(254),
 created_at TIMESTAMP(6) NOT NULL,
 updated_at TIMESTAMP(6) NOT NULL,
 PRIMARY KEY(id),
 CONSTRAINT uk_oauth_provider_user UNIQUE(provider,provider_user_id),
 CONSTRAINT fk_oauth_connection_user FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
 INDEX idx_oauth_connection_user(user_id)
) ENGINE=InnoDB;