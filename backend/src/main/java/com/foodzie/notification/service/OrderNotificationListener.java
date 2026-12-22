package com.foodzie.notification.service;
import com.foodzie.notification.domain.Notification;
import com.foodzie.notification.repository.NotificationRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor @Slf4j
public class OrderNotificationListener {
 private final NotificationRepository notifications;
 @KafkaListener(topics="foodzie.order-lifecycle",groupId="foodzie-notifications")
 public void onOrderEvent(OrderLifecycleEvent event){
  String message="Your order "+event.orderId()+" is now "+event.status()+".";
  notifications.save(Notification.builder().userId(event.userId()).notificationType("ORDER_UPDATE")
   .channel("IN_APP").title("Order update").message(message).status("CREATED").build());
  log.info("Stored order notification for user {}",event.userId());
 }
}