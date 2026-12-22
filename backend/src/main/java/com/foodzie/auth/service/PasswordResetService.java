package com.foodzie.auth.service;
import com.foodzie.auth.repository.RefreshTokenRepository;
import com.foodzie.auth.repository.UserAccountRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor @Slf4j
public class PasswordResetService {
 private final UserAccountRepository users;
 private final RefreshTokenRepository refreshTokens;
 private final PasswordEncoder encoder;
 private final ObjectProvider<JavaMailSender> mailSenders;
 @Value("${app.frontend-base-url:http://localhost:3001}") private String frontendBaseUrl;
 @Value("${spring.mail.username:}") private String from;
 private final SecureRandom random=new SecureRandom();
 @Transactional
 public void initiate(String email){
  users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).ifPresent(user->{
   byte[] bytes=new byte[32];random.nextBytes(bytes);
   String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
   user.setPasswordResetToken(hash(token));user.setPasswordResetExpiry(Instant.now().plusSeconds(900));users.save(user);
   JavaMailSender sender=mailSenders.getIfAvailable();
   if(sender==null){log.warn("Password reset requested but SMTP is not configured; no reset email was sent.");return;}
   try{
    SimpleMailMessage message=new SimpleMailMessage();message.setFrom(from.isBlank()?"no-reply@foodzie.local":from);
    message.setTo(user.getEmail());message.setSubject("Reset your Foodzie password");
    message.setText("Use this link within 15 minutes to reset your password: "+frontendBaseUrl+"/reset-password?token="+token);
    sender.send(message);
   }catch(Exception ex){log.error("Unable to send password reset email",ex);}
  });
 }
 @Transactional
 public void confirm(String token,String newPassword){
  if(newPassword==null||newPassword.length()<8||newPassword.length()>72)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Password must contain 8 to 72 characters");
  var user=users.findByPasswordResetToken(hash(token)).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or expired reset token"));
  if(user.getPasswordResetExpiry()==null||user.getPasswordResetExpiry().isBefore(Instant.now()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid or expired reset token");
  user.setPasswordHash(encoder.encode(newPassword));user.setPasswordResetToken(null);user.setPasswordResetExpiry(null);
  users.save(user);refreshTokens.deleteAllByUserId(user.getId());
 }
 private String hash(String value){
  try{return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
  catch(Exception e){throw new IllegalStateException("SHA-256 unavailable",e);}
 }
}