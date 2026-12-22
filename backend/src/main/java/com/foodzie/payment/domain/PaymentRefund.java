package com.foodzie.payment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import lombok.*;

@Entity
@Table(name = "payment_refunds")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentRefund {
    @Id @Column(length=36) private String id;
    @Column(name="payment_id",nullable=false,length=36) private String paymentId;
    @Column(name="gateway_refund_id",unique=true,length=128) private String gatewayRefundId;
    @Column(name="idempotency_key",nullable=false,unique=true,length=100) private String idempotencyKey;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    @Column(nullable=false,length=3) @Builder.Default private String currency="INR";
    @Column(length=500) private String reason;
    @Column(nullable=false,length=24) private String status;
    @Column(name="gateway_payload",columnDefinition="json") private String gatewayPayload;
    @Column(name="created_by",nullable=false,length=36) private String createdBy;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    @Column(name="updated_at",nullable=false) private Instant updatedAt;
    @PrePersist void create(){if(id==null)id=UUID.randomUUID().toString();Instant n=Instant.now();if(createdAt==null)createdAt=n;updatedAt=n;}
    @PreUpdate void update(){updatedAt=Instant.now();}
}