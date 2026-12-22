package com.foodzie.payment.repository;

import com.foodzie.payment.domain.PaymentRefund;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRefundRepository extends JpaRepository<PaymentRefund,String> {
    Optional<PaymentRefund> findByIdempotencyKey(String idempotencyKey);
    List<PaymentRefund> findAllByPaymentIdOrderByCreatedAtDesc(String paymentId);
    List<PaymentRefund> findAllByStatusOrderByCreatedAtAsc(String status);
}