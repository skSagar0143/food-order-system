package com.foodzie.order.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;
@Entity @Table(name="orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FoodOrder {
 @Id @Column(length=36) private String id;
 @Column(name="user_id",nullable=false,length=36) private String userId;
 @Column(name="restaurant_id",nullable=false,length=64) private String restaurantId;
 @Column(name="delivery_address_id",nullable=false) private Long deliveryAddressId;
 @Column(name="driver_user_id",length=36) private String driverUserId;
 @Column(nullable=false,length=40) private String status;
 @Column(name="total_amount",nullable=false,precision=12,scale=2) private BigDecimal totalAmount;
 @Column(nullable=false,length=3) @Builder.Default private String currency="INR";
 @Column(name="food_subtotal",nullable=false,precision=12,scale=2) private BigDecimal foodSubtotal;
 @Column(name="delivery_fee",nullable=false,precision=12,scale=2) @Builder.Default private BigDecimal deliveryFee=BigDecimal.ZERO;
 @Column(name="gst_amount",nullable=false,precision=12,scale=2) @Builder.Default private BigDecimal gstAmount=BigDecimal.ZERO;
 @Column(length=1000) private String notes;
 @OneToMany(mappedBy="order",cascade=CascadeType.ALL,orphanRemoval=true) @Builder.Default private List<OrderItem> items=new ArrayList<>();
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
 @PreUpdate void update(){updatedAt=Instant.now();}
}