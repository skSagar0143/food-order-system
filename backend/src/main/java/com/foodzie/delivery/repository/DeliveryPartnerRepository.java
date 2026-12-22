package com.foodzie.delivery.repository;
import com.foodzie.delivery.domain.DeliveryPartner;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface DeliveryPartnerRepository extends JpaRepository<DeliveryPartner,String> {
 Optional<DeliveryPartner> findByUserId(String userId);
 Optional<DeliveryPartner> findByUserIdAndCurrentStatus(String userId,String status);
 java.util.List<DeliveryPartner> findAllByKycStatusAndCurrentStatus(String kycStatus,String currentStatus);
}