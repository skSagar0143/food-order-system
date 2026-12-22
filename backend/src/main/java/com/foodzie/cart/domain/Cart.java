package com.foodzie.cart.domain;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="carts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36,unique=true) private String userId;
 @Column(name="restaurant_id",length=64) private String restaurantId;
 @OneToMany(mappedBy="cart",cascade=CascadeType.ALL,orphanRemoval=true) @Builder.Default private List<CartItem> items=new ArrayList<>();
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}