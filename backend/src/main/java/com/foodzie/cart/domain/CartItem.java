package com.foodzie.cart.domain;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.*;
@Entity @Table(name="cart_items",uniqueConstraints=@UniqueConstraint(name="uk_cart_item",columnNames={"cart_id","menu_item_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="cart_id",nullable=false) private Cart cart;
 @Column(name="menu_item_id",nullable=false,length=64) private String menuItemId;
 @Column(name="item_name",nullable=false,length=180) private String itemName;
 @Column(nullable=false) private Integer quantity;
 @Column(name="unit_price",nullable=false,precision=12,scale=2) private BigDecimal unitPrice;
}