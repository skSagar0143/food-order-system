package com.foodzie.auth.repository;

import com.foodzie.auth.domain.MfaToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface MfaTokenRepository extends JpaRepository<MfaToken, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select token from MfaToken token where token.tokenHash = :hash and token.tokenType = :type and token.used = false")
    Optional<MfaToken> lockUnusedToken(@Param("hash") String hash, @Param("type") String type);
    void deleteAllByUserIdAndTokenType(String userId, String tokenType);
}