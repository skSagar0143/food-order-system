package com.foodzie.auth.api;
import com.foodzie.auth.api.AuthDtos.AuthResponse;
import com.foodzie.auth.service.OAuthLoginCodeService;
import com.foodzie.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth/oauth") @RequiredArgsConstructor
public class OAuthExchangeController {
 private final OAuthLoginCodeService codes;
 public record ExchangeRequest(@NotBlank String code){}
 @PostMapping("/exchange")
 public ApiResponse<AuthResponse> exchange(@Valid @RequestBody ExchangeRequest body,HttpServletRequest request){
  return ApiResponse.ok(codes.exchange(body.code(),request.getHeader("User-Agent"),request.getRemoteAddr()));
 }
}