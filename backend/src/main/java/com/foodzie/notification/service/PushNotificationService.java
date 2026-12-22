package com.foodzie.notification.service;
import com.foodzie.notification.repository.PushSubscriptionRepository;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor @Slf4j
public class PushNotificationService {
 private final PushSubscriptionRepository subscriptions;
 public int sendToUser(String userId,String title,String body){
  if(FirebaseApp.getApps().isEmpty()){log.debug("Firebase is not configured; skipping push for user {}",userId);return 0;}
  int sent=0;
  for(var subscription:subscriptions.findAllByUserId(userId)){
   try{
    Message message=Message.builder().setToken(subscription.getToken())
     .setNotification(com.google.firebase.messaging.Notification.builder().setTitle(title).setBody(body).build())
     .putData("type","ORDER_UPDATE").build();
    FirebaseMessaging.getInstance().send(message);sent++;
   }catch(Exception ex){log.warn("Push notification failed for user {} and device {}",userId,subscription.getId(),ex);}
  }
  return sent;
 }
}