package com.foodzie.auth.domain;
import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;
@Entity @Table(name="audit_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",length=36) private String userId;
 @Column(name="actor_email",length=254) private String actorEmail;
 @Column(nullable=false,length=100) private String action;
 @Column(length=100) private String resource;
 @Column(name="resource_id",length=100) private String resourceId;
 @Column(name="ip_address",length=64) private String ipAddress;
 @Column(name="user_agent",length=512) private String userAgent;
 @Column(nullable=false,length=16) private String status;
 @Column(columnDefinition="json") private String details;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @PrePersist void create(){if(createdAt==null)createdAt=Instant.now();}
}