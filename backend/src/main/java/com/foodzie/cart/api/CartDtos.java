package com.foodzie.cart.api;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public final class CartDtos {
 private CartDtos(){}
 public record AddItemRequest(String restaurantId,String itemId,String itemName,Integer quantity,BigDecimal unitPrice){}
 public record UpdateItemRequest(Integer quantity){}
 public record CartItemResponse(String itemId,String itemName,Integer quantity,BigDecimal unitPrice,BigDecimal subtotal){}
 public record CartResponse(String id,String userEmail,String restaurantId,List<CartItemResponse> items,BigDecimal totalAmount,int totalItems,Instant createdAt,Instant updatedAt){}
}