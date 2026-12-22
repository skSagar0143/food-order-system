package com.foodzie.restaurant.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="menu_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MenuItem {
 @Id @Column(length=64) private String id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="restaurant_id",nullable=false) private Restaurant restaurant;
 @Column(nullable=false,length=180) private String name;
 @Column(columnDefinition="TEXT") private String description;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal price;
 @Column(length=100) private String category;
 @Column(name="image_url",length=1000) private String imageUrl;
 @Column(name="image_public_id",length=255) private String imagePublicId;
 @Column(name="is_available",nullable=false) @Builder.Default private boolean available=true;
 @Column(name="is_veg",nullable=false) @Builder.Default private boolean veg=false;
 @Column(precision=3,scale=2,nullable=false) @Builder.Default private BigDecimal rating=BigDecimal.ZERO;
 @Column(name="total_ratings",nullable=false) @Builder.Default private Integer totalRatings=0;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id="ITEM-"+UUID.randomUUID().toString().substring(0,8).toUpperCase();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}