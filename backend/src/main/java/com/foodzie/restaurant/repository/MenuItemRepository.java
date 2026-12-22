package com.foodzie.restaurant.repository;
import com.foodzie.restaurant.domain.MenuItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface MenuItemRepository extends JpaRepository<MenuItem,String> {
 List<MenuItem> findAllByRestaurantIdAndAvailableTrue(String restaurantId);
 List<MenuItem> findAllByRestaurantId(String restaurantId);
 org.springframework.data.domain.Page<MenuItem> findAllByRestaurant_Id(String restaurantId,org.springframework.data.domain.Pageable pageable);
}