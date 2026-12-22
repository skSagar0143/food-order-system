package com.foodzie.order.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/restaurants/orders") @RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
public class RestaurantOrderActionController {
 private final OrderService orders;
 public record AcceptRequest(Integer estimatedPrepTimeMinutes){}
 public record DeclineRequest(String reason){}
 @PostMapping("/{orderId}/accept")
 public ApiResponse<Void> accept(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId,@RequestBody(required=false) AcceptRequest request){
  orders.restaurantDecision(jwt.getClaimAsString("email"),orderId,true,null,request==null?null:request.estimatedPrepTimeMinutes());
  return ApiResponse.ok(null);
 }
 @PostMapping("/{orderId}/decline")
 public ApiResponse<Void> decline(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId,@RequestBody(required=false) DeclineRequest request){
  orders.restaurantDecision(jwt.getClaimAsString("email"),orderId,false,request==null?null:request.reason(),null);
  return ApiResponse.ok(null);
 }
}