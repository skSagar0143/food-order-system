package com.foodzie.user.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;
@Entity @Table(name="user_addresses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserAddress {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(length=60) private String label;
 @Column(name="recipient_name",length=160) private String recipientName;
 @Column(name="phone_number",length=30) private String phoneNumber;
 @Column(name="address_line",nullable=false,length=1000) private String addressLine;
 @Column(length=100) private String city;
 @Column(length=100) private String state;
 @Column(name="postal_code",length=16) private String postalCode;
 @Column(precision=10,scale=7) private BigDecimal latitude;
 @Column(precision=10,scale=7) private BigDecimal longitude;
 @Column(name="is_default",nullable=false) @Builder.Default private boolean defaultAddress=false;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}