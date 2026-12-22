package com.foodzie.realtime.websocket;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
@Component @RequiredArgsConstructor
public class JwtTrackingHandshakeInterceptor implements HandshakeInterceptor {
 private final JwtDecoder decoder;
 private final FoodOrderRepository orders;
 private final RestaurantRepository restaurants;
 @Override public boolean beforeHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Map<String,Object> attributes){
  try{
   String token=Arrays.stream(String.valueOf(request.getURI().getRawQuery()).split("&")).filter(p->p.startsWith("token=")).map(p->URLDecoder.decode(p.substring(6),StandardCharsets.UTF_8)).findFirst().orElse("");
   if(token.isBlank())return false;
   var jwt=decoder.decode(token);
   String[] parts=request.getURI().getPath().split("/");
   String orderId=parts.length>0?parts[parts.length-1]:"";
   if(orderId.isBlank())return false;
   var order=orders.findById(orderId).orElse(null);if(order==null)return false;
   String userId=jwt.getClaimAsString("userId");
   Object claim=jwt.getClaims().get("roles");
   List<?> roles=claim instanceof List<?> list?list:List.of();
   boolean admin=roles.contains("ROLE_ADMIN");
   boolean customer=order.getUserId().equals(userId);
   boolean driver=userId!=null&&userId.equals(order.getDriverUserId());
   boolean restaurant=restaurants.findById(order.getRestaurantId()).map(r->r.getOwnerUserId().equals(userId)).orElse(false);
   if(!(admin||customer||driver||restaurant))return false;
   attributes.put("foodzie.orderId",orderId);
   return true;
  }catch(Exception ex){return false;}
 }
 @Override public void afterHandshake(ServerHttpRequest request,ServerHttpResponse response,WebSocketHandler handler,Exception exception){}
}