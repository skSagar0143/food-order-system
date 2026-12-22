package com.foodzie.restaurant.realtime;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
@RestController @RequiredArgsConstructor
public class RestaurantOrderStreamController {
 private final RestaurantOrderStreamService streams;
 @GetMapping("/api/restaurants/{restaurantId}/orders/stream")
 public SseEmitter stream(@PathVariable String restaurantId,@RequestParam String token){return streams.subscribe(restaurantId,token);}
}