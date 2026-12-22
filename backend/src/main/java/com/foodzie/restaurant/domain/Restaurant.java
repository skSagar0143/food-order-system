package com.foodzie.restaurant.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="restaurants")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Restaurant {
 @Id @Column(length=64) private String id;
 @Column(name="owner_user_id",nullable=false,length=36) private String ownerUserId;
 @Column(nullable=false,length=180) private String name;
 @Column(columnDefinition="TEXT") private String description;
 @Column(name="address_text",length=1000) private String addressText;
 @Column(precision=10,scale=7) private BigDecimal latitude;
 @Column(precision=10,scale=7) private BigDecimal longitude;
 @Column(name="image_url",length=1000) private String imageUrl;
 @Column(name="image_public_id",length=255) private String imagePublicId;
 @Column(nullable=false,length=24) @Builder.Default private String status="CLOSED";
 @Column(name="gst_no",length=32) private String gstNo;
 @Column(name="fssai_no",length=32) private String fssaiNo;
 @Column(precision=3,scale=2,nullable=false) @Builder.Default private BigDecimal rating=BigDecimal.ZERO;
 @Column(name="total_ratings",nullable=false) @Builder.Default private Integer totalRatings=0;
 @Column(length=100) private String discount;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id="REST-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}