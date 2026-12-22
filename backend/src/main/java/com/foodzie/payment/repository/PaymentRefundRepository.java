package com.foodzie.payment.repository;

import com.foodzie.payment.domain.PaymentRefund;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRefundRepository extends JpaRepository<PaymentRefund,String> {
    Optional<PaymentRefund> findByIdempotencyKey(String idempotencyKey);
    List<PaymentRefund> findAllByPaymentIdOrderByCreatedAtDesc(String paymentId);
    List<PaymentRefund> findAllByStatusOrderByCreatedAtAsc(String status);
    @Query("select coalesce(sum(refund.amount), 0) from PaymentRefund refund where refund.paymentId = :paymentId and refund.status in :statuses")
    BigDecimal sumAmountByPaymentIdAndStatusIn(@Param("paymentId") String paymentId,
                                               @Param("statuses") List<String> statuses);
}