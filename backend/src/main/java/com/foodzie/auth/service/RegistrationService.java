package com.foodzie.auth.service;
import com.foodzie.auth.domain.*;
import com.foodzie.auth.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class RegistrationService {
 private final UserAccountRepository users;
 private final PasswordEncoder passwordEncoder;
 @Transactional
 public UserAccount registerCustomer(String email,String username,String fullName,String rawPassword){
  if(users.existsByEmailIgnoreCase(email))throw new IllegalArgumentException("Email already registered");
  if(users.existsByUsernameIgnoreCase(username))throw new IllegalArgumentException("Username already taken");
  if(rawPassword==null||rawPassword.length()<8)throw new IllegalArgumentException("Password must contain at least 8 characters");
  UserAccount user=UserAccount.builder().email(email.trim().toLowerCase()).username(username.trim())
   .fullName(fullName.trim()).passwordHash(passwordEncoder.encode(rawPassword))
   .role(UserRole.ROLE_USER).status(UserStatus.ACTIVE).build();
  return users.save(user);
 }
}