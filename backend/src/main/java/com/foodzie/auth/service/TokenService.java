package com.foodzie.auth.service;

import com.foodzie.auth.api.AuthDtos.AuthResponse;
import com.foodzie.auth.domain.RefreshToken;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.repository.RefreshTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final RefreshTokenRepository refreshTokens;

    @Transactional
    public AuthResponse issue(UserAccount user, String userAgent, String ip) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("foodzie")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(900))
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("email", user.getEmail())
                .claim("roles", Set.of(user.getRole().name()))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).keyId("foodzie-hs256").build();
        String access = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        String refresh = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8))
                + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(UUID.randomUUID().toString().getBytes(StandardCharsets.UTF_8));
        refreshTokens.save(RefreshToken.builder()
                .userId(user.getId())
                .tokenHash(hash(refresh))
                .deviceInfo(userAgent)
                .ipAddress(ip)
                .expiresAt(now.plusSeconds(30L * 24 * 60 * 60))
                .build());
        return new AuthResponse(access, refresh, "Bearer", 900, user.getId(), user.getEmail(),
                user.getUsername(), Set.of(user.getRole().name()), false, null);
    }

    public String hash(String value) {
        try {
            return Base64.getEncoder().encodeToString(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}