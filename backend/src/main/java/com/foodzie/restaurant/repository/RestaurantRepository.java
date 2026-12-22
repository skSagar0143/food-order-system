package com.foodzie.restaurant.repository;
import com.foodzie.restaurant.domain.Restaurant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RestaurantRepository extends JpaRepository<Restaurant,String> {
 Optional<Restaurant> findByOwnerUserId(String ownerUserId);
 java.util.List<Restaurant> findAllByStatus(String status);
}