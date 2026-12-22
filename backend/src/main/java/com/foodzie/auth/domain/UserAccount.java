package com.foodzie.auth.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity
@Table(name="users", uniqueConstraints={
 @UniqueConstraint(name="uk_users_email",columnNames="email"),
 @UniqueConstraint(name="uk_users_username",columnNames="username")})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAccount {
 @Id @Column(length=36,nullable=false,updatable=false) private String id;
 @Column(nullable=false,length=254) private String email;
 @Column(nullable=false,length=80) private String username;
 @Column(name="password_hash",nullable=false,length=100) private String passwordHash;
 @Column(name="full_name",nullable=false,length=160) private String fullName;
 @Column(name="phone_number",length=30) private String phoneNumber;
 @Column(name="profile_picture_url",length=1000) private String profilePictureUrl;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) @Builder.Default private UserStatus status=UserStatus.PENDING_VERIFICATION;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) @Builder.Default private UserRole role=UserRole.ROLE_USER;
 @Column(name="email_verified",nullable=false) @Builder.Default private boolean emailVerified=false;
 @Column(name="mfa_enabled",nullable=false) @Builder.Default private boolean mfaEnabled=false;
 @Column(name="mfa_secret",length=512) private String mfaSecret;
 @Column(name="password_reset_token",length=128) private String passwordResetToken;
 @Column(name="password_reset_expiry") private Instant passwordResetExpiry;
 @Column(name="last_login_at") private Instant lastLoginAt;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @Column(name="deleted_at") private Instant deletedAt;
 @PrePersist void onCreate(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void onUpdate(){updatedAt=Instant.now();}
 @Transient public boolean isActive(){return status==UserStatus.ACTIVE&&deletedAt==null;}
}