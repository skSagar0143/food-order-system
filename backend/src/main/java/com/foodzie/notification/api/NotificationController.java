package com.foodzie.notification.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.notification.domain.Notification;
import com.foodzie.notification.repository.NotificationRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/notifications") @RequiredArgsConstructor
public class NotificationController {
 private final NotificationRepository notifications;
 private final UserAccountRepository users;
 public record NotificationResponse(String id,String type,String channel,String title,String message,String status,Instant createdAt,Instant deliveredAt){}
 @GetMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<List<NotificationResponse>> list(@AuthenticationPrincipal Jwt jwt){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(jwt.getClaimAsString("email")).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  return ApiResponse.ok(notifications.findTop50ByUserIdOrderByCreatedAtDesc(user.getId()).stream().map(this::toResponse).toList());
 }
 @PatchMapping("/{id}/read") @PreAuthorize("isAuthenticated()")
 public ApiResponse<NotificationResponse> markRead(@AuthenticationPrincipal Jwt jwt,@PathVariable String id){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(jwt.getClaimAsString("email")).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  Notification n=notifications.findById(id).filter(x->x.getUserId().equals(user.getId())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Notification not found"));
  n.setStatus("READ");return ApiResponse.ok(toResponse(notifications.save(n)));
 }
 private NotificationResponse toResponse(Notification n){return new NotificationResponse(n.getId(),n.getNotificationType(),n.getChannel(),n.getTitle(),n.getMessage(),n.getStatus(),n.getCreatedAt(),n.getDeliveredAt());}
}