package com.foodzie.auth.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="refresh_tokens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshToken {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(name="token_hash",nullable=false,unique=true,length=128) private String tokenHash;
 @Column(name="device_info",length=512) private String deviceInfo;
 @Column(name="ip_address",length=64) private String ipAddress;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(nullable=false) @Builder.Default private boolean revoked=false;
 @Column(name="created_at",nullable=false) private Instant createdAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();if(createdAt==null)createdAt=Instant.now();}
}