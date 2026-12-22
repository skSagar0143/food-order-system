package com.foodzie.auth.repository;
import com.foodzie.auth.domain.RefreshToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,String> {
 Optional<RefreshToken> findByTokenHash(String tokenHash);
 void deleteAllByUserId(String userId);
}