package com.foodzie.order.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.order.api.OrderDtos.*;
import com.foodzie.order.service.OrderService;
import jakarta.validation.Valid;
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
@RestController @RequestMapping("/api/orders") @RequiredArgsConstructor
public class OrderController {
 private final OrderService orders;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 @PostMapping @PreAuthorize("isAuthenticated()") @ResponseStatus(HttpStatus.CREATED)
 public ApiResponse<OrderResponse> create(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody CreateOrderRequest request){return ApiResponse.ok(orders.create(email(jwt),request));}
 @GetMapping("/me") @PreAuthorize("isAuthenticated()")
 public ApiResponse<Page<OrderResponse>> mine(@AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="10") int size){
  if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid page or size");
  return ApiResponse.ok(orders.mine(email(jwt),PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"))));
 }
 @GetMapping("/{orderId}") @PreAuthorize("isAuthenticated()")
 public ApiResponse<OrderResponse> getMine(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId){return ApiResponse.ok(orders.getMine(email(jwt),orderId));}
 @GetMapping("/restaurant/{restaurantId}") @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
 public ApiResponse<Page<OrderResponse>> restaurantOrders(@AuthenticationPrincipal Jwt jwt,@PathVariable String restaurantId,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="5") int size){
  if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid page or size");
  return ApiResponse.ok(orders.restaurantOrders(email(jwt),restaurantId,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"))));
 }
 @PatchMapping("/{orderId}/status") @PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT','ROLE_DRIVER','ROLE_USER')")
 public ApiResponse<OrderResponse> updateStatus(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId,@RequestBody UpdateOrderStatusRequest request){return ApiResponse.ok(orders.updateStatus(email(jwt),orderId,request.status()));}
}