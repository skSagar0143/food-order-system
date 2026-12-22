package com.foodzie.recommendation.repository;
import com.foodzie.restaurant.domain.Restaurant;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
public interface RestaurantRecommendationRepository extends Repository<Restaurant,String> {
 interface RecommendationRow {
  String getId(); String getName(); String getDescription(); String getImageUrl();
  BigDecimal getRating(); Long getPopularity(); Long getPreferenceScore();
 }
 @Query(value = """
  WITH preferred_categories AS (
   SELECT mi.category AS category, COUNT(*) AS preference_count
   FROM orders customer_order
   JOIN order_items oi ON oi.order_id = customer_order.id
   JOIN menu_items mi ON mi.id = oi.menu_item_id
   WHERE customer_order.user_id = :userId
    AND customer_order.status NOT IN ('CANCELLED','REJECTED')
    AND mi.category IS NOT NULL
   GROUP BY mi.category
  )
  SELECT r.id AS id,r.name AS name,r.description AS description,r.image_url AS imageUrl,
   r.rating AS rating,COUNT(DISTINCT popularity_order.id) AS popularity,
   COALESCE(SUM(DISTINCT pc.preference_count),0) AS preferenceScore
  FROM restaurants r
  LEFT JOIN orders popularity_order ON popularity_order.restaurant_id=r.id
   AND popularity_order.status NOT IN ('CANCELLED','REJECTED')
  LEFT JOIN menu_items recommendation_item ON recommendation_item.restaurant_id=r.id
   AND recommendation_item.is_available=TRUE
  LEFT JOIN preferred_categories pc ON pc.category=recommendation_item.category
  WHERE r.status='OPEN'
  GROUP BY r.id,r.name,r.description,r.image_url,r.rating
  ORDER BY preferenceScore DESC,popularity DESC,r.rating DESC,r.name ASC
  """,nativeQuery=true)
 List<RecommendationRow> findForCustomer(@Param("userId") String userId,Pageable pageable);
}