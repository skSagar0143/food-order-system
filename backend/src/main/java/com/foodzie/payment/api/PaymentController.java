package com.foodzie.payment.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.payment.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/payments") @RequiredArgsConstructor
public class PaymentController {
 private final PaymentService payments;
 @PostMapping("/initiate") @PreAuthorize("isAuthenticated()")
 public ApiResponse<PaymentDtos.InitiatePaymentResponse> initiate(@AuthenticationPrincipal Jwt jwt,@RequestBody PaymentDtos.InitiatePaymentRequest request){
  return ApiResponse.ok(payments.initiate(jwt.getClaimAsString("email"),request.orderId()));
 }
 @PostMapping("/webhook")
 public ResponseEntity<Void> webhook(@RequestBody String payload,@RequestHeader("X-Razorpay-Signature") String signature){
  payments.handleWebhook(payload,signature);return ResponseEntity.ok().build();
 }
}