package com.foodzie.payment.repository;

import com.foodzie.payment.domain.Payment;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment,String> {
    Optional<Payment> findByOrderId(String orderId);
    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
    List<Payment> findAllByStatusInOrderByUpdatedAtAsc(List<String> statuses);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from Payment payment where payment.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") String id);
}