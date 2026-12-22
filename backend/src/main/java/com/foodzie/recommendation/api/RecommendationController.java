package com.foodzie.recommendation.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.recommendation.service.RecommendationService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/recommendations") @RequiredArgsConstructor
public class RecommendationController {
 private final RecommendationService recommendations;
 @GetMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<List<RecommendationService.Recommendation>> recommendations(
  @AuthenticationPrincipal Jwt jwt,@RequestParam(defaultValue="10") @Min(1) @Max(30) int limit) {
  return ApiResponse.ok(recommendations.forCustomer(jwt.getClaimAsString("userId"),limit));
 }
}