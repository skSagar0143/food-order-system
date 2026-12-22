package com.foodzie.auth.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="oauth_login_codes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OAuthLoginCode {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(name="code_hash",nullable=false,unique=true,length=128) private String codeHash;
 @Column(nullable=false) @Builder.Default private boolean used=false;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();if(createdAt==null)createdAt=Instant.now();}
}