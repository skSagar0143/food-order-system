package com.foodzie.restaurant.api;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public final class RestaurantAdminDtos {
 private RestaurantAdminDtos(){}
 public record CreateRestaurantRequest(@NotBlank String name,String description,String addressText,String imageUrl,BigDecimal latitude,BigDecimal longitude,String gstNo,String fssaiNo){}
 public record UpdateStatusRequest(@NotBlank String status){}
 public record AddMenuItemRequest(@NotBlank String name,String description,@NotNull @DecimalMin("0.01") BigDecimal price,String category,String imageUrl,boolean isVeg){}
 public record UpdateMenuItemRequest(String name,String description,BigDecimal price,String category,String imageUrl,Boolean isVeg,Boolean available){}
}