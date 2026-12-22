package com.foodzie.order.repository;
import com.foodzie.order.domain.FoodOrder;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FoodOrderRepository extends JpaRepository<FoodOrder,String> {
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select o from FoodOrder o where o.id = :id")
 Optional<FoodOrder> findByIdForUpdate(@Param("id") String id);
 Page<FoodOrder> findAllByUserIdOrderByCreatedAtDesc(String userId,Pageable pageable);
 Page<FoodOrder> findAllByRestaurantIdOrderByCreatedAtDesc(String restaurantId,Pageable pageable);
 java.util.List<FoodOrder> findAllByDriverUserIdAndStatusIn(String driverUserId,java.util.Collection<String> statuses);
}