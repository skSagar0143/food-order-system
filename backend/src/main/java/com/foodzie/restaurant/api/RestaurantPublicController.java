package com.foodzie.restaurant.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.restaurant.domain.MenuItem;
import com.foodzie.restaurant.domain.Restaurant;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/restaurants") @RequiredArgsConstructor
public class RestaurantPublicController {
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 @GetMapping("/{restaurantId}")
 public ApiResponse<RestaurantDtos.RestaurantResponse> getRestaurant(@PathVariable String restaurantId){
  Restaurant r=restaurants.findById(restaurantId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  return ApiResponse.ok(new RestaurantDtos.RestaurantResponse(r.getId(),null,r.getName(),r.getDescription(),r.getAddressText(),r.getLatitude(),r.getLongitude(),r.getImageUrl(),r.getImagePublicId(),r.getGstNo(),r.getFssaiNo(),r.getStatus(),r.getRating(),r.getTotalRatings(),r.getDiscount(),r.getCreatedAt(),r.getUpdatedAt(),List.of()));
 }
 @GetMapping("/{restaurantId}/menu")
 public ApiResponse<List<RestaurantDtos.MenuItemResponse>> getMenu(@PathVariable String restaurantId){
  if(!restaurants.existsById(restaurantId))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found");
  List<RestaurantDtos.MenuItemResponse> result=menuItems.findAllByRestaurantIdAndAvailableTrue(restaurantId).stream().map(this::toResponse).toList();
  return ApiResponse.ok(result);
 }
 private RestaurantDtos.MenuItemResponse toResponse(MenuItem m){
  return new RestaurantDtos.MenuItemResponse(m.getId(),m.getRestaurant().getId(),m.getName(),m.getDescription(),m.getPrice(),m.getCategory(),m.getImageUrl(),m.getImagePublicId(),m.isAvailable(),m.isVeg(),m.getRating(),m.getTotalRatings(),m.getUpdatedAt());
 }
}