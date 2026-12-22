package com.foodzie.notification.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.notification.domain.PushSubscription;
import com.foodzie.notification.repository.PushSubscriptionRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/push-subscriptions") @RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class PushSubscriptionController {
 private final PushSubscriptionRepository subscriptions;
 private final UserAccountRepository users;
 public record RegisterRequest(@NotBlank @Size(max=4096) String token,
  @NotBlank @Size(max=32) String platform,@Size(max=120) String deviceName){}
 @PostMapping
 public ApiResponse<Void> register(@AuthenticationPrincipal Jwt jwt,@Valid @RequestBody RegisterRequest request){
  String userId=jwt.getClaimAsString("userId");
  if(!users.existsById(userId))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found");
  PushSubscription subscription=subscriptions.findByToken(request.token()).orElseGet(PushSubscription::new);
  subscription.setUserId(userId);subscription.setToken(request.token());
  subscription.setPlatform(request.platform());subscription.setDeviceName(request.deviceName());
  subscriptions.save(subscription);return ApiResponse.ok(null);
 }
 @DeleteMapping
 public ApiResponse<Void> unregister(@AuthenticationPrincipal Jwt jwt,@RequestParam @NotBlank String token){
  subscriptions.deleteByUserIdAndToken(jwt.getClaimAsString("userId"),token);return ApiResponse.ok(null);
 }
}