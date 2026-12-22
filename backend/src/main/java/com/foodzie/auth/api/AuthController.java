package com.foodzie.auth.api;
import com.foodzie.auth.api.AuthDtos.*;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.UserStatus;
import com.foodzie.auth.repository.RefreshTokenRepository;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.auth.service.RegistrationService;
import com.foodzie.auth.service.TokenService;
import com.foodzie.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/auth") @RequiredArgsConstructor
public class AuthController {
 private final RegistrationService registration;
 private final UserAccountRepository users;
 private final RefreshTokenRepository refreshTokens;
 private final PasswordEncoder passwordEncoder;
 private final TokenService tokens;
 @PostMapping("/register")
 @ResponseStatus(HttpStatus.CREATED)
 public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request,HttpServletRequest http){
  UserAccount user=registration.registerCustomer(request.email(),request.username(),request.fullName(),request.password());
  return ApiResponse.ok(tokens.issue(user,http.getHeader("User-Agent"),http.getRemoteAddr()));
 }
 @PostMapping("/login")
 public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request,HttpServletRequest http){
  UserAccount user=users.findByEmailIgnoreCase(request.emailOrUsername()).or(()->users.findByUsernameIgnoreCase(request.emailOrUsername()))
   .orElseThrow(()->new BadCredentialsException("Invalid username/email or password"));
  if(user.getStatus()!=UserStatus.ACTIVE||user.getDeletedAt()!=null||!passwordEncoder.matches(request.password(),user.getPasswordHash()))
   throw new BadCredentialsException("Invalid username/email or password");
  user.setLastLoginAt(Instant.now());users.save(user);
  return ApiResponse.ok(tokens.issue(user,http.getHeader("User-Agent"),http.getRemoteAddr()));
 }
 @PostMapping("/refresh")
 public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request,HttpServletRequest http){
  var old=refreshTokens.findByTokenHash(tokens.hash(request.refreshToken())).orElseThrow(()->new BadCredentialsException("Invalid refresh token"));
  if(old.isRevoked()||old.getExpiresAt().isBefore(Instant.now()))throw new BadCredentialsException("Refresh token expired or revoked");
  old.setRevoked(true);refreshTokens.save(old);
  UserAccount user=users.findById(old.getUserId()).orElseThrow(()->new BadCredentialsException("User not found"));
  return ApiResponse.ok(tokens.issue(user,http.getHeader("User-Agent"),http.getRemoteAddr()));
 }
 @PostMapping("/logout")
 public ApiResponse<Void> logout(@Valid @RequestBody RefreshRequest request){
  refreshTokens.findByTokenHash(tokens.hash(request.refreshToken())).ifPresent(t->{t.setRevoked(true);refreshTokens.save(t);});
  return ApiResponse.ok(null);
 }
 @PostMapping("/logout-all")
 public ApiResponse<Void> logoutAll(org.springframework.security.core.Authentication authentication){
  String username=authentication.getName();
  users.findByUsernameIgnoreCase(username).ifPresent(u->refreshTokens.deleteAllByUserId(u.getId()));
  return ApiResponse.ok(null);
 }
}