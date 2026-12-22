package com.foodzie.common.web;
import com.foodzie.common.api.ApiResponse;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/v1")
public class HealthController {
 @GetMapping("/health") public ApiResponse<Map<String,String>> health() {
  return ApiResponse.ok(Map.of("application","food-order-monolith","status","UP"));
 }
}