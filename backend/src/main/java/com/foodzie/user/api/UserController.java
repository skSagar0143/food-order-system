package com.foodzie.user.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.user.api.UserDtos.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/users") @RequiredArgsConstructor
public class UserController {
 private final UserAccountRepository users;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 @GetMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<UserProfile> getMe(@AuthenticationPrincipal Jwt jwt){
  var u=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
  return ApiResponse.ok(new UserProfile(u.getId(),u.getEmail(),u.getFullName(),u.getPhoneNumber(),u.getProfilePictureUrl()));
 }
 @PutMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<UserProfile> update(@AuthenticationPrincipal Jwt jwt,@RequestBody UpdateProfileRequest request){
  var u=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
  if(request.fullName()!=null&&!request.fullName().isBlank())u.setFullName(request.fullName().trim());
  if(request.phoneNumber()!=null)u.setPhoneNumber(request.phoneNumber().trim());
  if(request.email()!=null&&!request.email().equalsIgnoreCase(u.getEmail())){
   if(users.existsByEmailIgnoreCase(request.email()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Email already in use");
   u.setEmail(request.email().trim().toLowerCase());
  }
  users.save(u);return ApiResponse.ok(new UserProfile(u.getId(),u.getEmail(),u.getFullName(),u.getPhoneNumber(),u.getProfilePictureUrl()));
 }
}