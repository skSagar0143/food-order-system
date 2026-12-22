package com.foodzie.delivery.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.delivery.api.DeliveryOfferDtos.AcceptOfferRequest;
import com.foodzie.delivery.service.DeliveryOfferService;
import com.foodzie.delivery.service.DriverOfferStreamService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
@RestController @RequiredArgsConstructor
public class DeliveryOfferController {
 private final DriverOfferStreamService streams;
 private final DeliveryOfferService offers;
 @GetMapping("/api/delivery/drivers/{driverId}/offers/stream")
 public SseEmitter stream(@PathVariable String driverId,@RequestParam String token){return streams.subscribe(driverId,token);}
 @PostMapping("/api/delivery/offers/{orderId}/accept") @PreAuthorize("hasAuthority('ROLE_DRIVER')")
 public ApiResponse<Void> accept(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId,@RequestBody AcceptOfferRequest request){offers.accept(jwt.getClaimAsString("email"),orderId,request.driverId());return ApiResponse.ok(null);}
 @PostMapping("/api/delivery/offers/{orderId}/decline") @PreAuthorize("hasAuthority('ROLE_DRIVER')")
 public ApiResponse<Void> decline(@AuthenticationPrincipal Jwt jwt,@PathVariable String orderId,@RequestParam String driverId){offers.decline(jwt.getClaimAsString("email"),orderId,driverId);return ApiResponse.ok(null);}
}