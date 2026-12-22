package com.foodzie.config;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.domain.UserStatus;
import com.foodzie.auth.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component @RequiredArgsConstructor @Slf4j
public class AdminBootstrap implements ApplicationRunner {
 private final UserAccountRepository users;
 private final PasswordEncoder encoder;
 @Value("${app.bootstrap-admin.email:}") private String email;
 @Value("${app.bootstrap-admin.username:}") private String username;
 @Value("${app.bootstrap-admin.password:}") private String password;
 @Override public void run(ApplicationArguments args){
  if(email.isBlank()||username.isBlank()||password.isBlank())return;
  if(password.length()<12)throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD must contain at least 12 characters");
  if(users.existsByEmailIgnoreCase(email))return;
  if(users.existsByUsernameIgnoreCase(username))throw new IllegalStateException("BOOTSTRAP_ADMIN_USERNAME is already in use");
  users.save(UserAccount.builder().email(email.trim().toLowerCase()).username(username.trim()).fullName("System Administrator")
   .passwordHash(encoder.encode(password)).role(UserRole.ROLE_ADMIN).status(UserStatus.ACTIVE).emailVerified(true).build());
  log.warn("Initial administrator account created from environment configuration; remove bootstrap credentials from runtime after first setup.");
 }
}