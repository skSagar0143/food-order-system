package com.foodzie.auth.service;

import com.foodzie.auth.api.AuthDtos.MfaSetupResponse;
import com.foodzie.auth.domain.MfaToken;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.repository.MfaTokenRepository;
import com.foodzie.auth.repository.UserAccountRepository;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MfaService {
    private static final String LOGIN_CHALLENGE = "LOGIN_CHALLENGE";
    private static final long CHALLENGE_TTL_SECONDS = 300;
    private static final long TOTP_STEP_SECONDS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final MfaTokenRepository mfaTokens;
    private final UserAccountRepository userAccounts;
    private final TokenService tokens;

    @Transactional
    public String createLoginChallenge(UserAccount user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        mfaTokens.deleteAllByUserIdAndTokenType(user.getId(), LOGIN_CHALLENGE);
        mfaTokens.save(MfaToken.builder()
                .userId(user.getId())
                .tokenHash(tokens.hash(challenge))
                .tokenType(LOGIN_CHALLENGE)
                .expiresAt(Instant.now().plusSeconds(CHALLENGE_TTL_SECONDS))
                .build());
        return challenge;
    }

    @Transactional
    public UserAccount verifyLoginChallenge(String challenge, String code) {
        MfaToken token = mfaTokens.lockUnusedToken(tokens.hash(challenge), LOGIN_CHALLENGE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "MFA challenge is invalid or expired"));
        if (token.getExpiresAt().isBefore(Instant.now())) {
            token.setUsed(true);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "MFA challenge is invalid or expired");
        }
        UserAccount user = loadUser(token.getUserId());
        if (!user.isMfaEnabled() || user.getMfaSecret() == null || !verifyTotp(user.getMfaSecret(), code)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authenticator code");
        }
        token.setUsed(true);
        return user;
    }

    @Transactional
    public MfaSetupResponse setupTotp(String userId) {
        UserAccount user = loadUser(userId);
        if (user.isMfaEnabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "MFA is already enabled");
        }
        byte[] secret = new byte[20];
        RANDOM.nextBytes(secret);
        String encoded = base32Encode(secret);
        user.setMfaSecret(encoded);
        String label = URLEncoder.encode("Foodzie:" + user.getEmail(), StandardCharsets.UTF_8);
        String issuer = URLEncoder.encode("Foodzie", StandardCharsets.UTF_8);
        String uri = "otpauth://totp/" + label + "?secret=" + encoded + "&issuer=" + issuer
                + "&algorithm=SHA1&digits=6&period=30";
        return new MfaSetupResponse(encoded, uri);
    }

    @Transactional
    public void enableTotp(String userId, String code) {
        UserAccount user = loadUser(userId);
        if (user.isMfaEnabled() || user.getMfaSecret() == null || !verifyTotp(user.getMfaSecret(), code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authenticator code is invalid");
        }
        user.setMfaEnabled(true);
    }

    @Transactional
    public void disableTotp(String userId, String code) {
        UserAccount user = loadUser(userId);
        if (!user.isMfaEnabled() || user.getMfaSecret() == null || !verifyTotp(user.getMfaSecret(), code)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Authenticator code is invalid");
        }
        user.setMfaEnabled(false);
        user.setMfaSecret(null);
        mfaTokens.deleteAllByUserIdAndTokenType(userId, LOGIN_CHALLENGE);
    }

    private UserAccount loadUser(String userId) {
        return userAccounts.findById(userId)
                .filter(user -> user.getDeletedAt() == null)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private boolean verifyTotp(String secret, String suppliedCode) {
        if (suppliedCode == null || !suppliedCode.matches("\\d{6}")) return false;
        byte[] key;
        try {
            key = base32Decode(secret);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        long counter = Instant.now().getEpochSecond() / TOTP_STEP_SECONDS;
        for (long offset = -1; offset <= 1; offset++) {
            String expected = generateTotp(key, counter + offset);
            if (MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
                    suppliedCode.getBytes(StandardCharsets.US_ASCII))) return true;
        }
        return false;
    }

    private String generateTotp(byte[] key, long counter) {
        try {
            byte[] data = new byte[8];
            for (int i = 7; i >= 0; i--) {
                data[i] = (byte) (counter & 0xff);
                counter >>>= 8;
            }
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(key, "HmacSHA1"));
            byte[] hash = mac.doFinal(data);
            int offset = hash[hash.length - 1] & 0x0f;
            int binary = ((hash[offset] & 0x7f) << 24)
                    | ((hash[offset + 1] & 0xff) << 16)
                    | ((hash[offset + 2] & 0xff) << 8)
                    | (hash[offset + 3] & 0xff);
            return String.format("%06d", binary % 1_000_000);
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to generate authenticator code", ex);
        }
    }

    private String base32Encode(byte[] bytes) {
        final char[] alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".toCharArray();
        StringBuilder out = new StringBuilder();
        int buffer = 0, bitsLeft = 0;
        for (byte value : bytes) {
            buffer = (buffer << 8) | (value & 0xff);
            bitsLeft += 8;
            while (bitsLeft >= 5) {
                out.append(alphabet[(buffer >> (bitsLeft - 5)) & 31]);
                bitsLeft -= 5;
            }
        }
        if (bitsLeft > 0) out.append(alphabet[(buffer << (5 - bitsLeft)) & 31]);
        return out.toString();
    }

    private byte[] base32Decode(String value) {
        String input = value.replace("=", "").replace(" ", "").toUpperCase();
        byte[] output = new byte[input.length() * 5 / 8];
        int buffer = 0, bitsLeft = 0, index = 0;
        for (char c : input.toCharArray()) {
            int digit = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567".indexOf(c);
            if (digit < 0) throw new IllegalArgumentException("Invalid Base32 secret");
            buffer = (buffer << 5) | digit;
            bitsLeft += 5;
            if (bitsLeft >= 8) {
                output[index++] = (byte) ((buffer >> (bitsLeft - 8)) & 0xff);
                bitsLeft -= 8;
            }
        }
        return output;
    }
}