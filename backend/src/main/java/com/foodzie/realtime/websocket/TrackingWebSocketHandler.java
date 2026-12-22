package com.foodzie.realtime.websocket;
import java.time.Instant;
import com.foodzie.realtime.RedisRealtimePublisher;
import lombok.RequiredArgsConstructor;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
@Component @Slf4j @RequiredArgsConstructor
public class TrackingWebSocketHandler extends TextWebSocketHandler {
 private final ConcurrentHashMap<String,Set<WebSocketSession>> sessions=new ConcurrentHashMap<>();
 private final RedisRealtimePublisher realtime;
 @Override public void afterConnectionEstablished(WebSocketSession session){
  Object id=session.getAttributes().get("foodzie.orderId");
  if(id==null){try{session.close(CloseStatus.NOT_ACCEPTABLE);}catch(Exception ignored){}return;}
  sessions.computeIfAbsent(id.toString(),k->new CopyOnWriteArraySet<>()).add(session);
 }
 @Override public void afterConnectionClosed(WebSocketSession session,CloseStatus status){
  Object id=session.getAttributes().get("foodzie.orderId");if(id==null)return;
  Set<WebSocketSession> set=sessions.get(id.toString());if(set!=null){set.remove(session);if(set.isEmpty())sessions.remove(id.toString());}
 }
 public void broadcastLocation(String orderId,double latitude,double longitude){realtime.driverLocation(orderId,latitude,longitude);}
 public void broadcastLocationLocal(String orderId,double latitude,double longitude){
  Set<WebSocketSession> set=sessions.get(orderId);if(set==null||set.isEmpty())return;
  String payload="{\"type\":\"DRIVER_LOCATION\",\"orderId\":\""+orderId+"\",\"latitude\":"+latitude+",\"longitude\":"+longitude+",\"timestamp\":\""+Instant.now()+"\"}";
  TextMessage message=new TextMessage(payload);
  for(WebSocketSession session:set){try{if(session.isOpen())session.sendMessage(message);}catch(Exception ex){log.debug("Unable to send tracking update for order {}",orderId,ex);}}
 }
}