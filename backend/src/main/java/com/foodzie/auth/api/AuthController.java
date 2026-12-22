package com.foodzie.auth.api;

import com.foodzie.auth.api.AuthDtos.*;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.UserStatus;
import com.foodzie.auth.repository.RefreshTokenRepository;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.auth.service.MfaService;
import com.foodzie.auth.service.RegistrationService;
import com.foodzie.auth.service.TokenService;
import com.foodzie.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final RegistrationService registration;
    private final UserAccountRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokens;
    private final MfaService mfa;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        UserAccount user = registration.registerCustomer(
                request.email(), request.username(), request.fullName(), request.password());
        return ApiResponse.ok(tokens.issue(user, http.getHeader("User-Agent"), http.getRemoteAddr()));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        UserAccount user = users.findByEmailIgnoreCase(request.emailOrUsername())
                .or(() -> users.findByUsernameIgnoreCase(request.emailOrUsername()))
                .orElseThrow(() -> new BadCredentialsException("Invalid username/email or password"));
        if (user.getStatus() != UserStatus.ACTIVE || user.getDeletedAt() != null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username/email or password");
        }
        user.setLastLoginAt(Instant.now());
        users.save(user);
        if (user.isMfaEnabled()) {
            String challenge = mfa.createLoginChallenge(user);
            return ApiResponse.ok(new AuthResponse(null, null, null, 0, user.getId(), user.getEmail(),
                    user.getUsername(), java.util.Set.of(user.getRole().name()), true, challenge));
        }
        return ApiResponse.ok(tokens.issue(user, http.getHeader("User-Agent"), http.getRemoteAddr()));
    }

    @PostMapping("/mfa/verify")
    public ApiResponse<AuthResponse> verifyMfa(
            @Valid @RequestBody MfaVerifyRequest request, HttpServletRequest http) {
        UserAccount user = mfa.verifyLoginChallenge(request.challengeToken(), request.otpCode());
        return ApiResponse.ok(tokens.issue(user, http.getHeader("User-Agent"), http.getRemoteAddr()));
    }

    @GetMapping("/mfa/status")
    public ApiResponse<Boolean> mfaStatus(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(currentUser(jwt).isMfaEnabled());
    }

    @PostMapping("/mfa/setup")
    public ApiResponse<MfaSetupResponse> setupMfa(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(mfa.setupTotp(currentUser(jwt).getId()));
    }

    @PostMapping("/mfa/enable")
    public ApiResponse<Void> enableMfa(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MfaCodeRequest request) {
        mfa.enableTotp(currentUser(jwt).getId(), request.code());
        return ApiResponse.ok(null);
    }

    @PostMapping("/mfa/disable")
    public ApiResponse<Void> disableMfa(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody MfaCodeRequest request) {
        mfa.disableTotp(currentUser(jwt).getId(), request.code());
        return ApiResponse.ok(null);
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(
            @Valid @RequestBody RefreshRequest request, HttpServletRequest http) {
        var old = refreshTokens.findByTokenHash(tokens.hash(request.refreshToken()))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if (old.isRevoked() || old.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired or revoked");
        }
        old.setRevoked(true);
        refreshTokens.save(old);
        UserAccount user = users.findById(old.getUserId())
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        if (user.getDeletedAt() != null || user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("User account is not active");
        }
        return ApiResponse.ok(tokens.issue(user, http.getHeader("User-Agent"), http.getRemoteAddr()));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshRequest request) {
        refreshTokens.findByTokenHash(tokens.hash(request.refreshToken())).ifPresent(t -> {
            t.setRevoked(true);
            refreshTokens.save(t);
        });
        return ApiResponse.ok(null);
    }

    @PostMapping("/logout-all")
    public ApiResponse<Void> logoutAll(org.springframework.security.core.Authentication authentication) {
        users.findByUsernameIgnoreCase(authentication.getName())
                .ifPresent(user -> refreshTokens.deleteAllByUserId(user.getId()));
        return ApiResponse.ok(null);
    }

    private UserAccount currentUser(Jwt jwt) {
        return users.findById(jwt.getClaimAsString("userId"))
                .filter(user -> user.getDeletedAt() == null && user.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new BadCredentialsException("User account is not active"));
    }
}