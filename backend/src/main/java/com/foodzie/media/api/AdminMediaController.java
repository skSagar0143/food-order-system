package com.foodzie.media.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.media.service.ImageUploadService;
import com.foodzie.restaurant.repository.MenuItemRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/admin") @RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
public class AdminMediaController {
 private final ImageUploadService images;
 private final RestaurantRepository restaurants;
 private final MenuItemRepository menuItems;
 private final UserAccountRepository users;
 @PostMapping("/restaurants/upload-image")
 public Map<String,String> uploadTemporary(@RequestParam("file") MultipartFile file){return Map.of("imageUrl",images.upload(file).secureUrl());}
 @PostMapping("/restaurants/{restaurantId}/image")
 public ApiResponse<ImageUploadService.UploadedImage> uploadRestaurant(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@RequestParam("image") MultipartFile file){
  var r=restaurants.findById(restaurantId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
  checkOwner(jwt,r.getOwnerUserId());var uploaded=images.upload(file);r.setImageUrl(uploaded.secureUrl());r.setImagePublicId(uploaded.publicId());restaurants.save(r);
  return ApiResponse.ok(uploaded);
 }
 @PostMapping({"/menu-items/{itemId}/upload-image","/restaurants/menu-items/{itemId}/upload-image"})
 public Map<String,String> uploadMenuItem(@AuthenticationPrincipal Jwt jwt,@PathVariable String itemId,@RequestParam("file") MultipartFile file){
  var m=menuItems.findById(itemId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Menu item not found"));
  checkOwner(jwt,m.getRestaurant().getOwnerUserId());var uploaded=images.upload(file);m.setImageUrl(uploaded.secureUrl());m.setImagePublicId(uploaded.publicId());menuItems.save(m);
  return Map.of("imageUrl",uploaded.secureUrl());
 }
 private void checkOwner(Jwt jwt,String ownerId){
  String userId=jwt.getClaimAsString("userId");
  var user=users.findById(userId).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  if(!ownerId.equals(userId)&&user.getRole()!=com.foodzie.auth.domain.UserRole.ROLE_ADMIN)throw new ResponseStatusException(HttpStatus.FORBIDDEN,"You do not own this restaurant");
 }
}