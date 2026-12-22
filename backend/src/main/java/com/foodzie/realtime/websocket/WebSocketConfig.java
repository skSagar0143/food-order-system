package com.foodzie.realtime.websocket;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
@Configuration @EnableWebSocket @RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {
 private final TrackingWebSocketHandler trackingHandler;
 private final JwtTrackingHandshakeInterceptor jwtInterceptor;
 @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry){
  registry.addHandler(trackingHandler,"/ws/track/**").addInterceptors(jwtInterceptor)
   .setAllowedOriginPatterns("http://localhost:*","http://127.0.0.1:*");
 }
}