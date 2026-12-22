package com.foodzie.user.repository;
import com.foodzie.user.domain.UserAddress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserAddressRepository extends JpaRepository<UserAddress,Long> {
 Optional<UserAddress> findByIdAndUserId(Long id,String userId);
 List<UserAddress> findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(String userId);
}