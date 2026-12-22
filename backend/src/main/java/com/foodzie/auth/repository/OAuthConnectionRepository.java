package com.foodzie.auth.repository;
import com.foodzie.auth.domain.OAuthConnection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OAuthConnectionRepository extends JpaRepository<OAuthConnection,String>{
 Optional<OAuthConnection> findByProviderAndProviderUserId(String provider,String providerUserId);
 List<OAuthConnection> findAllByUserId(String userId);
 boolean existsByUserIdAndProvider(String userId,String provider);
}