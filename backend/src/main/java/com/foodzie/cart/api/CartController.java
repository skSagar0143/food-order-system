package com.foodzie.cart.api;
import com.foodzie.cart.api.CartDtos.*;
import com.foodzie.cart.service.CartService;
import com.foodzie.common.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/cart") @RequiredArgsConstructor
public class CartController {
 private final CartService carts;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 @GetMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<CartResponse> getCart(@AuthenticationPrincipal Jwt jwt){return ApiResponse.ok(carts.getCart(email(jwt)));}
 @PostMapping("/items") @PreAuthorize("isAuthenticated()")
 public ApiResponse<CartResponse> addItem(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody AddItemRequest request){return ApiResponse.ok(carts.addItem(email(jwt),request));}
 @PatchMapping("/items/{itemId}") @PreAuthorize("isAuthenticated()")
 public ApiResponse<CartResponse> updateItem(@AuthenticationPrincipal Jwt jwt,@PathVariable String itemId,@RequestBody UpdateItemRequest request){return ApiResponse.ok(carts.updateItem(email(jwt),itemId,request.quantity()));}
 @DeleteMapping("/items/{itemId}") @PreAuthorize("isAuthenticated()")
 public ApiResponse<CartResponse> removeItem(@AuthenticationPrincipal Jwt jwt,@PathVariable String itemId){return ApiResponse.ok(carts.removeItem(email(jwt),itemId));}
 @DeleteMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<Void> clearCart(@AuthenticationPrincipal Jwt jwt){carts.clearCart(email(jwt));return ApiResponse.ok(null);}
}