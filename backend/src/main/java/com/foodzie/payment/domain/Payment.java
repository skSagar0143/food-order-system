package com.foodzie.payment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Payment {
    @Id @Column(length = 36) private String id;
    @Column(name = "order_id", nullable = false, length = 36, unique = true) private String orderId;
    @Column(name = "user_id", nullable = false, length = 36) private String userId;
    @Column(nullable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) @Builder.Default private String currency = "INR";
    @Column(nullable = false, length = 32) @Builder.Default private String gateway = "RAZORPAY";
    @Column(name = "gateway_order_id", unique = true, length = 128) private String gatewayOrderId;
    @Column(name = "gateway_payment_id", length = 128) private String gatewayPaymentId;
    @Column(name = "gateway_signature", length = 512) private String gatewaySignature;
    @Column(nullable = false, length = 32) private String status;
    @Column(name = "refunded_amount", nullable = false, precision = 12, scale = 2)
    @Builder.Default private BigDecimal refundedAmount = BigDecimal.ZERO;
    @Column(name = "last_reconciled_at") private Instant lastReconciledAt;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;
    @PrePersist void create() { if (id == null) id = UUID.randomUUID().toString(); Instant n=Instant.now(); if(createdAt==null)createdAt=n; updatedAt=n; }
    @PreUpdate void update() { updatedAt=Instant.now(); }
}