package com.foodzie.recommendation.service;
import com.foodzie.recommendation.repository.RestaurantRecommendationRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class RecommendationService {
 private final RestaurantRecommendationRepository recommendations;
 public record Recommendation(String restaurantId,String name,String description,String imageUrl,
  BigDecimal rating,long popularityScore,long preferenceScore) {}
 @Transactional(readOnly=true)
 public List<Recommendation> forCustomer(String userId,int limit) {
  return recommendations.findForCustomer(userId,PageRequest.of(0,limit)).stream()
   .map(row->new Recommendation(row.getId(),row.getName(),row.getDescription(),row.getImageUrl(),
    row.getRating(),row.getPopularity()==null?0:row.getPopularity(),
    row.getPreferenceScore()==null?0:row.getPreferenceScore())).toList();
 }
}