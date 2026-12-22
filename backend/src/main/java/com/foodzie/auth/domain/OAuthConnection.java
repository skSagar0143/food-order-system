package com.foodzie.auth.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="oauth_connections")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OAuthConnection {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(nullable=false,length=32) private String provider;
 @Column(name="provider_user_id",nullable=false,length=160) private String providerUserId;
 @Column(name="provider_email",length=254) private String providerEmail;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}