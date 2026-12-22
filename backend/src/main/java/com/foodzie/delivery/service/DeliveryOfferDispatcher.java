package com.foodzie.delivery.service;
import com.foodzie.delivery.api.DeliveryOfferDtos.DeliveryOffer;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import com.foodzie.user.repository.UserAddressRepository;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
@Component @RequiredArgsConstructor @Slf4j
public class DeliveryOfferDispatcher {
 private final FoodOrderRepository orders;
 private final RestaurantRepository restaurants;
 private final UserAddressRepository addresses;
 private final DeliveryPartnerRepository drivers;
 private final StringRedisTemplate redis;
 private final DriverOfferStreamService streams;
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void onOrderAccepted(OrderLifecycleEvent event){
  if(!"READY_FOR_PICKUP".equals(event.status()))return;
  var order=orders.findById(event.orderId()).orElse(null);if(order==null)return;
  var restaurant=restaurants.findById(order.getRestaurantId()).orElse(null);if(restaurant==null)return;
  var address=addresses.findById(order.getDeliveryAddressId()).orElse(null);if(address==null)return;
  double pickupLat=restaurant.getLatitude()==null?0:restaurant.getLatitude().doubleValue();
  double pickupLon=restaurant.getLongitude()==null?0:restaurant.getLongitude().doubleValue();
  for(var driver:drivers.findAllByKycStatusAndCurrentStatus("APPROVED","IDLE")){
   String raw=redis.opsForValue().get("driver:location:"+driver.getId());if(raw==null)continue;
   try{
    String[] parts=raw.split(",");double lat=Double.parseDouble(parts[0]),lon=Double.parseDouble(parts[1]);
    if(distanceKm(lat,lon,pickupLat,pickupLon)>5.0)continue;
    if(Boolean.TRUE.equals(redis.hasKey("delivery:declined:"+order.getId()+":"+driver.getId())))continue;
    redis.opsForValue().set("delivery:offer:"+order.getId()+":"+driver.getId(),"1",Duration.ofSeconds(30));
    streams.publish(driver.getId(),new DeliveryOffer(order.getId(),restaurant.getId(),restaurant.getName(),restaurant.getAddressText(),address.getAddressLine(),order.getDeliveryFee(),30));
   }catch(Exception ex){log.debug("Ignoring malformed live location for driver {}",driver.getId());}
  }
 }
 private double distanceKm(double lat1,double lon1,double lat2,double lon2){
  double dLat=Math.toRadians(lat2-lat1),dLon=Math.toRadians(lon2-lon1);
  double a=Math.sin(dLat/2)*Math.sin(dLat/2)+Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*Math.sin(dLon/2)*Math.sin(dLon/2);
  return 6371*2*Math.atan2(Math.sqrt(a),Math.sqrt(1-a));
 }
}