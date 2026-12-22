package com.foodzie.delivery.service;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.delivery.api.DriverDtos.*;
import com.foodzie.delivery.domain.DeliveryPartner;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.realtime.websocket.TrackingWebSocketHandler;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.geo.Point;
@Service @RequiredArgsConstructor
public class DriverService {
 private final DeliveryPartnerRepository drivers;
 private final UserAccountRepository users;
 private final StringRedisTemplate redis;
 private final FoodOrderRepository orders;
 private final TrackingWebSocketHandler tracking;
 @Transactional
 public DriverResponse register(String email,RegisterDriverRequest request){
  var user=user(email);
  if(drivers.findByUserId(user.getId()).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Driver profile already exists");
  var driver=drivers.save(DeliveryPartner.builder().userId(user.getId()).vehicleType(request.vehicleType()).cityZone(request.cityZone()).build());
  return response(driver,user);
 }
 @Transactional(readOnly=true)
 public DriverResponse profile(String email){
  var user=user(email);
  var driver=drivers.findByUserId(user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver profile not found"));
  return response(driver,user);
 }
 @Transactional(readOnly=true)
 public DriverResponse getDriver(String email,String driverId){
  var caller=user(email);
  var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
  if(!driver.getUserId().equals(caller.getId())&&!caller.getRole().name().equals("ROLE_ADMIN"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your driver profile");
  var owner=users.findById(driver.getUserId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver user not found"));
  return response(driver,owner);
 }
 @Transactional
 public DriverResponse updateStatus(String email,String driverId,String status){
  var user=user(email);
  var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
  if(!driver.getUserId().equals(user.getId())&&!user.getRole().name().equals("ROLE_ADMIN"))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Not your driver profile");
  if(!java.util.List.of("OFFLINE","IDLE","DELIVERING").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid driver status");
  if("PENDING".equals(driver.getKycStatus())&&"IDLE".equals(status))throw new ResponseStatusException(HttpStatus.CONFLICT,"KYC approval is required before going online");
  driver.setCurrentStatus(status);return response(drivers.save(driver),user);
 }
 public void ping(String email,double latitude,double longitude,String cityZone){
  var user=user(email);
  var driver=drivers.findByUserId(user.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver profile not found"));
  if(!"APPROVED".equals(driver.getKycStatus()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Driver KYC is not approved");
  String key="drivers:geo:"+(cityZone==null||cityZone.isBlank()?"default":cityZone.toLowerCase().replaceAll("[^a-z0-9-]",""));
  redis.opsForGeo().add(key,new Point(longitude,latitude),driver.getId());
  redis.expire(key,Duration.ofMinutes(2));
  redis.opsForValue().set("driver:location:"+driver.getId(),latitude+","+longitude+","+Instant.now(),Duration.ofMinutes(2));
  if(cityZone!=null)driver.setCityZone(cityZone);
  drivers.save(driver);
  orders.findAllByDriverUserIdAndStatusIn(user.getId(),java.util.List.of("OUT_FOR_DELIVERY")).forEach(o->tracking.broadcastLocation(o.getId(),latitude,longitude));
 }
 private com.foodzie.auth.domain.UserAccount user(String email){return users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));}
 private DriverResponse response(DeliveryPartner d,com.foodzie.auth.domain.UserAccount u){return new DriverResponse(d.getId(),u.getFullName(),u.getPhoneNumber(),u.getEmail(),d.getVehicleType(),d.getKycStatus(),d.getCurrentStatus(),d.getCityZone(),d.getCreatedAt());}
}