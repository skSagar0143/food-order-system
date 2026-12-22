package com.foodzie.order.repository;
import com.foodzie.order.domain.FoodOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FoodOrderRepository extends JpaRepository<FoodOrder,String> {
 Page<FoodOrder> findAllByUserIdOrderByCreatedAtDesc(String userId,Pageable pageable);
 Page<FoodOrder> findAllByRestaurantIdOrderByCreatedAtDesc(String restaurantId,Pageable pageable);
 java.util.List<FoodOrder> findAllByDriverUserIdAndStatusIn(String driverUserId,java.util.Collection<String> statuses);
}