package com.foodzie.delivery.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.delivery.api.DriverDtos.*;
import com.foodzie.delivery.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/drivers") @RequiredArgsConstructor
public class DriverController {
 private final DriverService drivers;
 private String email(Jwt jwt){return jwt.getClaimAsString("email");}
 @PostMapping @PreAuthorize("hasAuthority('ROLE_DRIVER')") @ResponseStatus(HttpStatus.CREATED)
 public ApiResponse<DriverResponse> register(@AuthenticationPrincipal Jwt jwt,@RequestBody RegisterDriverRequest request){return ApiResponse.ok(drivers.register(email(jwt),request));}
 @GetMapping("/profile") @PreAuthorize("hasAuthority('ROLE_DRIVER')")
 public ApiResponse<DriverResponse> profile(@AuthenticationPrincipal Jwt jwt){return ApiResponse.ok(drivers.profile(email(jwt)));}
 @GetMapping("/{driverId}") @PreAuthorize("hasAnyAuthority('ROLE_DRIVER','ROLE_ADMIN')")
 public ApiResponse<DriverResponse> get(@AuthenticationPrincipal Jwt jwt,@PathVariable String driverId){return ApiResponse.ok(drivers.getDriver(email(jwt),driverId));}
 @PatchMapping("/{driverId}/status") @PreAuthorize("hasAnyAuthority('ROLE_DRIVER','ROLE_ADMIN')")
 public ApiResponse<DriverResponse> status(@AuthenticationPrincipal Jwt jwt,@PathVariable String driverId,@RequestBody UpdateDriverStatusRequest request){return ApiResponse.ok(drivers.updateStatus(email(jwt),driverId,request.status()));}
 @PostMapping("/location/ping") @PreAuthorize("hasAuthority('ROLE_DRIVER')")
 public ApiResponse<Void> ping(@AuthenticationPrincipal Jwt jwt,@RequestBody LocationPingRequest request){drivers.ping(email(jwt),request.latitude(),request.longitude(),request.cityZone());return ApiResponse.ok(null);}
}