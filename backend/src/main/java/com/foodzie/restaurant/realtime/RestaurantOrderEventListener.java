package com.foodzie.restaurant.realtime;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
@Component @RequiredArgsConstructor
public class RestaurantOrderEventListener {
 private final RestaurantRepository restaurants;
 private final UserAccountRepository users;
 private final RestaurantOrderStreamService streams;
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void onOrderCreated(OrderLifecycleEvent event){
  if(!"PENDING".equals(event.status()))return;
  if(!restaurants.existsById(event.restaurantId()))return;
  String email=users.findById(event.userId()).map(u->u.getEmail()).orElse("");
  streams.publish(event.restaurantId(),new RestaurantOrderStreamService.PendingOrder(event.orderId(),event.restaurantId(),email,Instant.now().toString(),event.status()));
 }
}