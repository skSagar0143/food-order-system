package com.foodzie.payment.service;

import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.payment.domain.Payment;
import com.foodzie.payment.domain.PaymentRefund;
import com.foodzie.payment.repository.PaymentRefundRepository;
import com.foodzie.payment.repository.PaymentRepository;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentRefundService {
    private static final List<String> RESERVED_STATUSES = List.of("PROCESSING", "UNKNOWN", "PENDING");
    private final PaymentRepository payments;
    private final PaymentRefundRepository refunds;
    private final UserAccountRepository users;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${razorpay.key-id:}") private String keyId;
    @Value("${razorpay.key-secret:}") private String keySecret;

    @Transactional
    public PaymentRefund refund(String adminEmail, String paymentId, BigDecimal requestedAmount,
                                String reason, String idempotencyKey) {
        if (idempotencyKey == null || !idempotencyKey.matches("[A-Za-z0-9_-]{10,100}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must be 10-100 letters, numbers, underscores or hyphens");
        }
        var admin = users.findByEmailIgnoreCaseAndDeletedAtIsNull(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        Payment payment = payments.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
        if (payment.getGatewayPaymentId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Payment has no captured gateway payment reference");
        }

        PaymentRefund refund = refunds.findByIdempotencyKey(idempotencyKey).orElse(null);
        BigDecimal reserved = refunds.sumAmountByPaymentIdAndStatusIn(paymentId, RESERVED_STATUSES);
        if (reserved == null) reserved = BigDecimal.ZERO;
        BigDecimal availableExcludingThisRequest = payment.getAmount()
                .subtract(payment.getRefundedAmount()).subtract(reserved);
        if (refund != null) {
            if (!refund.getPaymentId().equals(paymentId)
                    || (requestedAmount != null && requestedAmount.compareTo(refund.getAmount()) != 0)
                    || !Objects.equals(reason, refund.getReason())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "This idempotency key is already associated with a different refund request");
            }
            if (!List.of("UNKNOWN", "PROCESSING").contains(refund.getStatus())) return refund;
            availableExcludingThisRequest = availableExcludingThisRequest.add(refund.getAmount());
        } else {
            if (!"SUCCESS".equals(payment.getStatus())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Only captured payments can be refunded");
            }
            BigDecimal amount = requestedAmount == null ? availableExcludingThisRequest : requestedAmount;
            if (amount.signum() <= 0 || amount.scale() > 2 || amount.compareTo(availableExcludingThisRequest) > 0) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Refund amount must be positive and within the unreserved refundable balance");
            }
            refund = refunds.save(PaymentRefund.builder()
                    .paymentId(paymentId).idempotencyKey(idempotencyKey).amount(amount)
                    .currency(payment.getCurrency()).reason(reason).createdBy(admin.getId())
                    .status("PROCESSING").build());
        }

        if (refund.getAmount().compareTo(availableExcludingThisRequest) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Other refunds have reserved the remaining refundable balance");
        }
        if (keyId == null || keyId.isBlank() || keySecret == null || keySecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Razorpay credentials are not configured");
        }

        try {
            JSONObject body = new JSONObject().put("amount", refund.getAmount().movePointRight(2).intValueExact());
            if (refund.getReason() != null && !refund.getReason().isBlank()) {
                body.put("notes", new JSONObject().put("reason",
                        refund.getReason().substring(0, Math.min(200, refund.getReason().length()))));
            }
            HttpResponse<String> response = http.send(
                    refundRequest(payment.getGatewayPaymentId(), body.toString(), idempotencyKey),
                    HttpResponse.BodyHandlers.ofString());
            JSONObject result = new JSONObject(response.body());
            refund.setGatewayPayload(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                int code = response.statusCode();
                refund.setStatus(code == 409 ? "UNKNOWN" : "FAILED");
                log.warn("Razorpay rejected refund for payment {} with HTTP {}: {}",
                        paymentId, code, result.optString("error_description", "gateway error"));
                return refunds.save(refund);
            }
            refund.setGatewayRefundId(result.optString("id", null));
            String gatewayStatus = result.optString("status", "pending");
            refund.setStatus("processed".equalsIgnoreCase(gatewayStatus) ? "PROCESSED" : "PENDING");
            if ("PROCESSED".equals(refund.getStatus())) {
                payment.setRefundedAmount(payment.getRefundedAmount().add(refund.getAmount()));
                if (payment.getRefundedAmount().compareTo(payment.getAmount()) >= 0) payment.setStatus("REFUNDED");
                payments.save(payment);
            }
            return refunds.save(refund);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            refund.setStatus("UNKNOWN");
            log.warn("Refund outcome unknown after interrupted gateway request for payment {}", paymentId);
            return refunds.save(refund);
        } catch (Exception ex) {
            refund.setStatus("UNKNOWN");
            log.error("Refund outcome unknown for payment {}", paymentId, ex);
            return refunds.save(refund);
        }
    }

    @Transactional
    public PaymentRefund retry(String adminEmail, String refundId) {
        PaymentRefund refund = refunds.findById(refundId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Refund not found"));
        if (!List.of("UNKNOWN", "PROCESSING").contains(refund.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only unknown or processing refunds can be retried");
        }
        return refund(adminEmail, refund.getPaymentId(), refund.getAmount(),
                refund.getReason(), refund.getIdempotencyKey());
    }

    private HttpRequest refundRequest(String gatewayPaymentId, String body, String idempotencyKey) {
        String credentials = Base64.getEncoder().encodeToString(
                (keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
        return HttpRequest.newBuilder()
                .uri(URI.create("https://api.razorpay.com/v1/payments/" + gatewayPaymentId + "/refund"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Basic " + credentials)
                .header("Content-Type", "application/json")
                .header("X-Refund-Idempotency", idempotencyKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
    }

    @Transactional(readOnly = true)
    public List<PaymentRefund> listByStatus(String status) {
        return refunds.findAllByStatusOrderByCreatedAtAsc(status);
    }

    @Transactional
    public PaymentRefund reconcile(String refundId) {
        PaymentRefund refund = refunds.findById(refundId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Refund not found"));
        if (refund.getGatewayRefundId() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Refund has no gateway reference; retry the same idempotent request or inspect Razorpay dashboard");
        }
        try {
            String credentials = Base64.getEncoder().encodeToString(
                    (keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/refunds/" + refund.getGatewayRefundId()))
                    .timeout(Duration.ofSeconds(20)).header("Authorization", "Basic " + credentials).GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Razorpay refund lookup failed");
            }
            JSONObject result = new JSONObject(response.body());
            String status = result.optString("status", "pending");
            refund.setGatewayPayload(response.body());
            if ("processed".equalsIgnoreCase(status)) {
                Payment payment = payments.findByIdForUpdate(refund.getPaymentId()).orElseThrow();
                if (!"PROCESSED".equals(refund.getStatus())) {
                    payment.setRefundedAmount(payment.getRefundedAmount().add(refund.getAmount()));
                    if (payment.getRefundedAmount().compareTo(payment.getAmount()) >= 0) payment.setStatus("REFUNDED");
                    payments.save(payment);
                }
                refund.setStatus("PROCESSED");
            } else if ("failed".equalsIgnoreCase(status)) {
                refund.setStatus("FAILED");
            } else {
                refund.setStatus("PENDING");
            }
            return refunds.save(refund);
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Refund reconciliation failed for {}", refundId, ex);
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Refund reconciliation failed");
        }
    }
}