package com.foodzie.payment.repository;
import com.foodzie.payment.domain.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaymentRepository extends JpaRepository<Payment,String> {
 Optional<Payment> findByOrderId(String orderId);
 Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
}