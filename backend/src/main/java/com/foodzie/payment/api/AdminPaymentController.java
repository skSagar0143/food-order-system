package com.foodzie.payment.api;

import com.foodzie.common.api.ApiResponse;
import com.foodzie.payment.domain.PaymentRefund;
import com.foodzie.payment.service.PaymentRefundService;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminPaymentController {
    private final PaymentRefundService refunds;

    public record RefundRequest(
            @DecimalMin(value="0.01") @Digits(integer=10, fraction=2) BigDecimal amount,
            String reason) {}

    @PostMapping("/{paymentId}/refunds")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PaymentRefund> refund(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String paymentId,
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @RequestBody(required=false) RefundRequest request) {
        return ApiResponse.ok(refunds.refund(jwt.getClaimAsString("email"), paymentId,
                request == null ? null : request.amount(),
                request == null ? null : request.reason(), idempotencyKey));
    }

    @GetMapping("/refunds")
    public ApiResponse<List<PaymentRefund>> pendingRefunds(
            @RequestParam(defaultValue="PENDING") String status) {
        if (!List.of("PENDING", "UNKNOWN", "FAILED", "PROCESSING").contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported refund status");
        }
        return ApiResponse.ok(refunds.listByStatus(status));
    }

    @PostMapping("/refunds/{refundId}/retry")
    public ApiResponse<PaymentRefund> retry(@AuthenticationPrincipal Jwt jwt, @PathVariable String refundId) {
        return ApiResponse.ok(refunds.retry(jwt.getClaimAsString("email"), refundId));
    }

    @PostMapping("/refunds/{refundId}/reconcile")
    public ApiResponse<PaymentRefund> reconcile(@PathVariable String refundId) {
        return ApiResponse.ok(refunds.reconcile(refundId));
    }
}