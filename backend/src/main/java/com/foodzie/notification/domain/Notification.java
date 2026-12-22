package com.foodzie.notification.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(name="notification_type",nullable=false,length=32) private String notificationType;
 @Column(nullable=false,length=24) private String channel;
 @Column(length=180) private String title;
 @Column(nullable=false,length=2000) private String message;
 @Column(nullable=false,length=24) private String status;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="delivered_at") private Instant deliveredAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();if(createdAt==null)createdAt=Instant.now();}
}