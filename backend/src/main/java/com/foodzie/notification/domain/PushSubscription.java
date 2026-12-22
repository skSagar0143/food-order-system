package com.foodzie.notification.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="push_subscriptions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PushSubscription {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(nullable=false,length=4096) private String token;
 @Column(nullable=false,length=32) private String platform;
 @Column(name="device_name",length=120) private String deviceName;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}