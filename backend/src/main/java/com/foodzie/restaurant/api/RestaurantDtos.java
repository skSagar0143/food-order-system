package com.foodzie.restaurant.api;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public final class RestaurantDtos {
 private RestaurantDtos(){}
 public record RestaurantResponse(String id,String ownerEmail,String name,String description,String addressText,BigDecimal latitude,BigDecimal longitude,String imageUrl,String imagePublicId,String gstNo,String fssaiNo,String status,BigDecimal rating,Integer totalRatings,String discount,Instant createdAt,Instant updatedAt,List<MenuItemResponse> menuItems){}
 public record MenuItemResponse(String id,String restaurantId,String name,String description,BigDecimal price,String category,String imageUrl,String imagePublicId,boolean available,boolean isVeg,BigDecimal rating,Integer totalRatings,Instant updatedAt){}
}