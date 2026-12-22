package com.foodzie.auth.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;

public final class AuthDtos {
    private AuthDtos() {}

    public record RegisterRequest(
            @Email @NotBlank String email,
            @NotBlank @Size(min = 3, max = 80) String username,
            @NotBlank @Size(min = 2, max = 160) String fullName,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    public record LoginRequest(@NotBlank String emailOrUsername, @NotBlank String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record MfaVerifyRequest(
            @NotBlank String challengeToken,
            @NotBlank @Pattern(regexp = "\\d{6}") String otpCode) {}
    public record MfaCodeRequest(@NotBlank @Pattern(regexp = "\\d{6}") String code) {}
    public record MfaSetupResponse(String secret, String otpauthUri) {}
    public record AuthResponse(
            String accessToken,
            String refreshToken,
            String tokenType,
            long expiresIn,
            String userId,
            String email,
            String username,
            Set<String> roles,
            boolean mfaRequired,
            String mfaChallengeToken) {}
}