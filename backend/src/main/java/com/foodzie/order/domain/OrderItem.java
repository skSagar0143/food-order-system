package com.foodzie.order.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;
@Entity @Table(name="order_items")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false) private FoodOrder order;
 @Column(name="menu_item_id",nullable=false,length=64) private String menuItemId;
 @Column(name="item_name",nullable=false,length=180) private String itemName;
 @Column(nullable=false) private Integer quantity;
 @Column(name="price_at_purchase",nullable=false,precision=12,scale=2) private BigDecimal priceAtPurchase;
}