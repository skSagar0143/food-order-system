package com.foodzie.restaurant.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.restaurant.domain.MenuItem;
import com.foodzie.restaurant.domain.Restaurant;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/admin/restaurants") @RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
public class RestaurantAdminController {
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 private final UserAccountRepository users;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 private String ownerId(String email){return users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found")).getId();}
 @GetMapping("/mine")
 public ApiResponse<RestaurantDtos.RestaurantResponse> mine(@AuthenticationPrincipal Jwt jwt){
  Restaurant r=restaurants.findByOwnerUserId(ownerId(email(jwt))).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  return ApiResponse.ok(toRestaurant(r));
 }
 @PostMapping
 @ResponseStatus(HttpStatus.CREATED)
 public ApiResponse<RestaurantDtos.RestaurantResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody RestaurantAdminDtos.CreateRestaurantRequest request){
  String owner=ownerId(email(jwt));
  Restaurant r=restaurants.findByOwnerUserId(owner).orElseGet(()->Restaurant.builder().ownerUserId(owner).status("CLOSED").build());
  r.setName(request.name());r.setDescription(request.description());r.setAddressText(request.addressText());r.setLatitude(request.latitude());r.setLongitude(request.longitude());r.setGstNo(request.gstNo());r.setFssaiNo(request.fssaiNo());
  if(request.imageUrl()!=null)r.setImageUrl(request.imageUrl());
  return ApiResponse.ok(toRestaurant(restaurants.save(r)));
 }
 @PutMapping("/{restaurantId}/status")
 public ApiResponse<RestaurantDtos.RestaurantResponse> updateStatus(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@Valid @RequestBody RestaurantAdminDtos.UpdateStatusRequest request){
  Restaurant r=owned(restaurantId,email(jwt));
  if(!List.of("OPEN","CLOSED").contains(request.status()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Status must be OPEN or CLOSED");
  r.setStatus(request.status());return ApiResponse.ok(toRestaurant(restaurants.save(r)));
 }
 @GetMapping("/{restaurantId}/menu")
 public ApiResponse<Page<RestaurantDtos.MenuItemResponse>> menu(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  owned(restaurantId,email(jwt));if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid page or size");
  Page<MenuItem> result=menuItems.findAllByRestaurant_Id(restaurantId,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"id")));
  return ApiResponse.ok(result.map(this::toMenu));
 }
 @PostMapping("/{restaurantId}/menu")
 public ApiResponse<RestaurantDtos.MenuItemResponse> addMenu(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@Valid @RequestBody RestaurantAdminDtos.AddMenuItemRequest request){
  Restaurant r=owned(restaurantId,email(jwt));
  MenuItem m=MenuItem.builder().restaurant(r).name(request.name()).description(request.description()).price(request.price()).category(request.category()).imageUrl(request.imageUrl()).veg(request.isVeg()).available(true).build();
  return ApiResponse.ok(toMenu(menuItems.save(m)));
 }
 @PatchMapping("/{restaurantId}/menu/{itemId}")
 public ApiResponse<RestaurantDtos.MenuItemResponse> updateMenu(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@PathVariable String itemId,@RequestBody RestaurantAdminDtos.UpdateMenuItemRequest request){
  owned(restaurantId,email(jwt));
  MenuItem m=menuItems.findById(itemId).filter(x->x.getRestaurant().getId().equals(restaurantId)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Menu item not found"));
  if(request.name()!=null)m.setName(request.name());if(request.description()!=null)m.setDescription(request.description());if(request.price()!=null){if(request.price().signum()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Price must be positive");m.setPrice(request.price());}
  if(request.category()!=null)m.setCategory(request.category());if(request.imageUrl()!=null)m.setImageUrl(request.imageUrl());if(request.isVeg()!=null)m.setVeg(request.isVeg());if(request.available()!=null)m.setAvailable(request.available());
  return ApiResponse.ok(toMenu(menuItems.save(m)));
 }
 @DeleteMapping("/{restaurantId}/menu/{itemId}")
 public ApiResponse<Void> archiveMenuItem(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@PathVariable String itemId){
  owned(restaurantId,email(jwt));
  MenuItem item=menuItems.findById(itemId).filter(x->x.getRestaurant().getId().equals(restaurantId))
   .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Menu item not found"));
  item.setAvailable(false);
  menuItems.save(item);
  return ApiResponse.ok(null);
 }
 private Restaurant owned(String id,String email){
  Restaurant r=restaurants.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  String owner=ownerId(email);if(!r.getOwnerUserId().equals(owner)&&!users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).map(u->u.getRole().name().equals("ROLE_ADMIN")).orElse(false))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not own this restaurant");
  return r;
 }
 private RestaurantDtos.RestaurantResponse toRestaurant(Restaurant r){
  String ownerEmail=users.findById(r.getOwnerUserId()).map(u->u.getEmail()).orElse("");
  return new RestaurantDtos.RestaurantResponse(r.getId(),ownerEmail,r.getName(),r.getDescription(),r.getAddressText(),r.getLatitude(),r.getLongitude(),r.getImageUrl(),r.getImagePublicId(),r.getGstNo(),r.getFssaiNo(),r.getStatus(),r.getRating(),r.getTotalRatings(),r.getDiscount(),r.getCreatedAt(),r.getUpdatedAt(),menuItems.findAllByRestaurantId(r.getId()).stream().map(this::toMenu).toList());
 }
 private RestaurantDtos.MenuItemResponse toMenu(MenuItem m){return new RestaurantDtos.MenuItemResponse(m.getId(),m.getRestaurant().getId(),m.getName(),m.getDescription(),m.getPrice(),m.getCategory(),m.getImageUrl(),m.getImagePublicId(),m.isAvailable(),m.isVeg(),m.getRating(),m.getTotalRatings(),m.getUpdatedAt());}
}