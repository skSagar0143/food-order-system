package com.foodzie.user.api;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.user.api.UserDtos.*;
import com.foodzie.user.domain.UserAddress;
import com.foodzie.user.repository.UserAddressRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/v1/address") @RequiredArgsConstructor
public class AddressController {
 private final UserAddressRepository addresses;
 private final UserAccountRepository users;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 @GetMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<List<AddressResponse>> list(@AuthenticationPrincipal Jwt jwt){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  return ApiResponse.ok(addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(user.getId()).stream().map(this::toResponse).toList());
 }
 @PostMapping @PreAuthorize("isAuthenticated()")
 public ApiResponse<AddressResponse> save(@AuthenticationPrincipal Jwt jwt,@RequestBody SaveAddressRequest request){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email(jwt)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  if(request.formattedAddress()==null||request.formattedAddress().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Address is required");
  boolean makeDefault=addresses.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(user.getId()).isEmpty();
  UserAddress a=UserAddress.builder().userId(user.getId()).label(request.label()==null?"Home":request.label())
   .recipientName(user.getFullName()).phoneNumber(user.getPhoneNumber()).addressLine(request.formattedAddress())
   .postalCode(request.postCode()).latitude(request.latitude()).longitude(request.longitude()).defaultAddress(makeDefault).build();
  return ApiResponse.ok(toResponse(addresses.save(a)));
 }
 private AddressResponse toResponse(UserAddress a){return new AddressResponse(String.valueOf(a.getId()),a.getLabel(),a.getAddressLine(),a.getLatitude(),a.getLongitude(),a.isDefaultAddress());}
}