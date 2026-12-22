package com.foodzie.admin.api;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/admin") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminUserController {
 private final UserAccountRepository users;
 private final DeliveryPartnerRepository drivers;
 public record RoleRequest(@NotBlank String role){}
 public record KycRequest(@NotBlank String status){}
 @PatchMapping("/users/{userId}/role")
 public ApiResponse<Void> assignRole(@PathVariable String userId,@RequestBody RoleRequest request){
  UserRole role;try{role=UserRole.valueOf(request.role());}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid role");}
  var user=users.findById(userId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"User not found"));
  user.setRole(role);users.save(user);return ApiResponse.ok(null);
 }
 @PatchMapping("/drivers/{driverId}/kyc")
 public ApiResponse<Void> updateDriverKyc(@PathVariable String driverId,@RequestBody KycRequest request){
  if(!java.util.List.of("PENDING","APPROVED","REJECTED").contains(request.status()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid KYC status");
  var driver=drivers.findById(driverId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Driver not found"));
  driver.setKycStatus(request.status());drivers.save(driver);return ApiResponse.ok(null);
 }
}