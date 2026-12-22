package com.foodzie.delivery.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="delivery_partners")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class DeliveryPartner {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36,unique=true) private String userId;
 @Column(name="vehicle_type",length=32) private String vehicleType;
 @Column(name="kyc_status",nullable=false,length=32) @Builder.Default private String kycStatus="PENDING";
 @Column(name="current_status",nullable=false,length=32) @Builder.Default private String currentStatus="OFFLINE";
 @Column(name="city_zone",length=120) private String cityZone;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}