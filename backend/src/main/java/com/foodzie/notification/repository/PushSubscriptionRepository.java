package com.foodzie.notification.repository;
import com.foodzie.notification.domain.PushSubscription;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PushSubscriptionRepository extends JpaRepository<PushSubscription,String>{
 List<PushSubscription> findAllByUserId(String userId);
 Optional<PushSubscription> findByToken(String token);
 void deleteByUserIdAndToken(String userId,String token);
}