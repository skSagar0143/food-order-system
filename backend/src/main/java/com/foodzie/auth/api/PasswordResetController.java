package com.foodzie.auth.api;
import com.foodzie.auth.service.PasswordResetService;
import com.foodzie.common.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth/password-reset") @RequiredArgsConstructor
public class PasswordResetController {
 private final PasswordResetService passwordReset;
 public record InitiateRequest(@Email @NotBlank String email){}
 public record ConfirmRequest(@NotBlank String token,@NotBlank @Size(min=8,max=72) String newPassword){}
 @PostMapping
 public ApiResponse<Void> initiate(@Valid @RequestBody InitiateRequest request){passwordReset.initiate(request.email());return ApiResponse.ok(null);}
 @PostMapping("/confirm")
 public ApiResponse<Void> confirm(@Valid @RequestBody ConfirmRequest request){passwordReset.confirm(request.token(),request.newPassword());return ApiResponse.ok(null);}
}