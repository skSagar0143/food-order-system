package com.foodzie.realtime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodzie.delivery.api.DeliveryOfferDtos.DeliveryOffer;
import com.foodzie.restaurant.realtime.RestaurantOrderStreamService.PendingOrder;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor @Slf4j
public class RedisRealtimePublisher {
 public static final String CHANNEL="foodzie:realtime:v1";
 private final StringRedisTemplate redis;
 private final ObjectMapper mapper;
 public void driverOffer(String driverId,DeliveryOffer offer){publish("DRIVER_OFFER",driverId,offer);}
 public void restaurantOrder(String restaurantId,PendingOrder order){publish("RESTAURANT_ORDER",restaurantId,order);}
 public void driverLocation(String orderId,double latitude,double longitude){
  publish("DRIVER_LOCATION",orderId,Map.of("latitude",latitude,"longitude",longitude));
 }
 private void publish(String type,String targetId,Object payload){
  try{redis.convertAndSend(CHANNEL,mapper.writeValueAsString(Map.of("type",type,"targetId",targetId,"payload",payload)));}
  catch(Exception ex){log.error("Unable to publish realtime event {}",type,ex);throw new IllegalStateException("Realtime event publish failed",ex);}
 }
}