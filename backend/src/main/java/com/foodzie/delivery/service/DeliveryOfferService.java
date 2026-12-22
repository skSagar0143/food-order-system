package com.foodzie.delivery.service;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import com.foodzie.order.repository.FoodOrderRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class DeliveryOfferService {
 private final UserAccountRepository users;
 private final DeliveryPartnerRepository drivers;
 private final FoodOrderRepository orders;
 private final StringRedisTemplate redis;
 private final ApplicationEventPublisher events;
 private final JdbcTemplate jdbc;
 @Transactional
 public void accept(String email,String orderId,String driverId){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
  if(!driver.getUserId().equals(user.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Driver profile does not belong to this user");
  if(!"APPROVED".equals(driver.getKycStatus())||!"IDLE".equals(driver.getCurrentStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Driver is not available");
  String offerKey="delivery:offer:"+orderId+":"+driverId;
  if(!Boolean.TRUE.equals(redis.hasKey(offerKey)))throw new ResponseStatusException(HttpStatus.CONFLICT,"This delivery offer has expired or was not assigned to you");
  var order=orders.findByIdForUpdate(orderId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  if(!"READY_FOR_PICKUP".equals(order.getStatus())||order.getDriverUserId()!=null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Delivery offer is no longer available");
  order.setDriverUserId(user.getId());order.setStatus("OUT_FOR_DELIVERY");driver.setCurrentStatus("DELIVERING");
  orders.save(order);drivers.save(driver);redis.delete(offerKey);
  jdbc.update("INSERT INTO driver_earnings (id, driver_id, total_earnings, total_deliveries, active_deliveries, todays_earnings, last_earnings_date, created_at, updated_at) VALUES (UUID(), ?, 0, 0, 1, 0, CURRENT_DATE, CURRENT_TIMESTAMP(6), CURRENT_TIMESTAMP(6)) ON DUPLICATE KEY UPDATE active_deliveries = active_deliveries + 1, updated_at = CURRENT_TIMESTAMP(6)", user.getId());
  events.publishEvent(new OrderLifecycleEvent(order.getId(),order.getUserId(),order.getRestaurantId(),order.getStatus(),order.getTotalAmount(),Instant.now()));
 }
 public void decline(String email,String orderId,String driverId){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
  if(!driver.getUserId().equals(user.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Driver profile does not belong to this user");
  redis.delete("delivery:offer:"+orderId+":"+driverId);
  redis.opsForValue().set("delivery:declined:"+orderId+":"+driverId,"1",Duration.ofMinutes(30));
 }
}