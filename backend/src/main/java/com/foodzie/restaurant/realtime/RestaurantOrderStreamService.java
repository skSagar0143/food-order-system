package com.foodzie.restaurant.realtime;
import com.foodzie.restaurant.repository.RestaurantRepository;
import com.foodzie.realtime.RedisRealtimePublisher;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
@Service @RequiredArgsConstructor
public class RestaurantOrderStreamService {
 public record PendingOrder(String orderId,String restaurantId,String userEmail,String receivedAt,String status){}
 private final JwtDecoder decoder;
 private final RestaurantRepository restaurants;
 private final RedisRealtimePublisher realtime;
 private final Map<String,Set<SseEmitter>> streams=new ConcurrentHashMap<>();
 public SseEmitter subscribe(String restaurantId,String token){
  try{
   var jwt=decoder.decode(token);Object roles=jwt.getClaims().get("roles");
   if(!(roles instanceof List<?> list)||( !list.contains("ROLE_RESTAURANT")&&!list.contains("ROLE_ADMIN")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Restaurant role required");
   var restaurant=restaurants.findById(restaurantId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Restaurant not found"));
   if(!restaurant.getOwnerUserId().equals(jwt.getClaimAsString("userId"))&&!list.contains("ROLE_ADMIN"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Restaurant does not belong to this user");
   SseEmitter emitter=new SseEmitter(0L);streams.computeIfAbsent(restaurantId,k->ConcurrentHashMap.newKeySet()).add(emitter);
   Runnable remove=()->{Set<SseEmitter> set=streams.get(restaurantId);if(set!=null){set.remove(emitter);if(set.isEmpty())streams.remove(restaurantId);}};
   emitter.onCompletion(remove);emitter.onTimeout(remove);emitter.onError(e->remove.run());
   emitter.send(SseEmitter.event().name("connected").data(Map.of("restaurantId",restaurantId)));return emitter;
  }catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid stream token");}
 }
 public void publish(String restaurantId,PendingOrder payload){realtime.restaurantOrder(restaurantId,payload);}
 public void publishLocal(String restaurantId,PendingOrder payload){
  Set<SseEmitter> set=streams.get(restaurantId);if(set==null)return;
  for(SseEmitter emitter:set){try{emitter.send(SseEmitter.event().name("new_order").data(payload));}catch(IOException e){set.remove(emitter);}}
 }
}