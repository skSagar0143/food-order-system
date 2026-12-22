package com.foodzie.realtime;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodzie.delivery.api.DeliveryOfferDtos.DeliveryOffer;
import com.foodzie.delivery.service.DriverOfferStreamService;
import com.foodzie.realtime.websocket.TrackingWebSocketHandler;
import com.foodzie.restaurant.realtime.RestaurantOrderStreamService;
import com.foodzie.restaurant.realtime.RestaurantOrderStreamService.PendingOrder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor @Slf4j
public class RedisRealtimeSubscriber implements MessageListener {
 private final ObjectMapper mapper;
 private final DriverOfferStreamService driverStreams;
 private final RestaurantOrderStreamService restaurantStreams;
 private final TrackingWebSocketHandler tracking;
 @Override public void onMessage(Message message,byte[] pattern){
  try{
   JsonNode root=mapper.readTree(message.getBody());
   String type=root.path("type").asText();
   String target=root.path("targetId").asText();
   JsonNode payload=root.path("payload");
   switch(type){
    case "DRIVER_OFFER" -> driverStreams.publishLocal(target,mapper.treeToValue(payload,DeliveryOffer.class));
    case "RESTAURANT_ORDER" -> restaurantStreams.publishLocal(target,mapper.treeToValue(payload,PendingOrder.class));
    case "DRIVER_LOCATION" -> tracking.broadcastLocationLocal(target,payload.path("latitude").asDouble(),payload.path("longitude").asDouble());
    default -> log.warn("Ignoring unknown realtime event type {}",type);
   }
  }catch(Exception ex){log.error("Unable to consume realtime event from Redis",ex);}
 }
}