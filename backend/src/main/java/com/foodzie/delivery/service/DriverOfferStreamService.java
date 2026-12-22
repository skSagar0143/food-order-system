package com.foodzie.delivery.service;
import com.foodzie.delivery.api.DeliveryOfferDtos.DeliveryOffer;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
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
public class DriverOfferStreamService {
 private final JwtDecoder decoder;
 private final DeliveryPartnerRepository drivers;
 private final RedisRealtimePublisher realtime;
 private final Map<String,Set<SseEmitter>> streams=new ConcurrentHashMap<>();
 public SseEmitter subscribe(String driverId,String token){
  try{
   var jwt=decoder.decode(token);
   Object roles=jwt.getClaims().get("roles");
   if(!(roles instanceof List<?> list)||!list.contains("ROLE_DRIVER"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Driver role required");
   var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
   if(!driver.getUserId().equals(jwt.getClaimAsString("userId")))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Driver profile does not belong to this user");
   SseEmitter emitter=new SseEmitter(0L);
   streams.computeIfAbsent(driverId,k->ConcurrentHashMap.newKeySet()).add(emitter);
   Runnable remove=()->{Set<SseEmitter> set=streams.get(driverId);if(set!=null){set.remove(emitter);if(set.isEmpty())streams.remove(driverId);}};
   emitter.onCompletion(remove);emitter.onTimeout(remove);emitter.onError(e->remove.run());
   emitter.send(SseEmitter.event().name("connected").data(Map.of("driverId",driverId)));
   return emitter;
  }catch(ResponseStatusException e){throw e;}catch(Exception e){throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid stream token");}
 }
 public void publish(String driverId,DeliveryOffer offer){realtime.driverOffer(driverId,offer);}
 public void publishLocal(String driverId,DeliveryOffer offer){
  Set<SseEmitter> set=streams.get(driverId);if(set==null)return;
  for(SseEmitter emitter:set){try{emitter.send(SseEmitter.event().name("DELIVERY_OFFER").data(offer));}catch(IOException ex){set.remove(emitter);}}
 }
}