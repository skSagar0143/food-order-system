package com.foodzie.notification.api;
import com.foodzie.common.api.ApiResponse;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/push-config")
public class PushConfigController {
 @Value("${firebase.web-api-key:}") private String apiKey;
 @Value("${firebase.web-auth-domain:}") private String authDomain;
 @Value("${firebase.web-project-id:}") private String projectId;
 @Value("${firebase.web-app-id:}") private String appId;
 @Value("${firebase.vapid-key:}") private String vapidKey;
 public record PushConfig(Map<String,String> firebaseConfig,String vapidKey){}
 @GetMapping
 public ApiResponse<PushConfig> config(){
  if(apiKey.isBlank()||authDomain.isBlank()||projectId.isBlank()||appId.isBlank()||vapidKey.isBlank())
   throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Browser push is not configured");
  return ApiResponse.ok(new PushConfig(Map.of("apiKey",apiKey,"authDomain",authDomain,
   "projectId",projectId,"appId",appId),vapidKey));
 }
}