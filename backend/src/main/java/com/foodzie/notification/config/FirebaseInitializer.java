package com.foodzie.notification.config;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import java.io.FileInputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
@Component @Slf4j
public class FirebaseInitializer {
 @Value("${firebase.credentials-path:}") private String credentialsPath;
 @Value("${firebase.project-id:}") private String projectId;
 @PostConstruct
 public void initialize(){
  if(credentialsPath==null||credentialsPath.isBlank()){
   log.info("Firebase push notifications disabled; FIREBASE_CREDENTIALS_PATH is not configured");return;
  }
  if(!FirebaseApp.getApps().isEmpty())return;
  try(FileInputStream stream=new FileInputStream(credentialsPath)){
   FirebaseOptions.Builder options=FirebaseOptions.builder().setCredentials(GoogleCredentials.fromStream(stream));
   if(projectId!=null&&!projectId.isBlank())options.setProjectId(projectId);
   FirebaseApp.initializeApp(options.build());
   log.info("Firebase Admin SDK initialized for push notifications");
  }catch(Exception ex){log.error("Firebase initialization failed; push notifications remain disabled",ex);}
 }
}