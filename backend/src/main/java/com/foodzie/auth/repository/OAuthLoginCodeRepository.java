package com.foodzie.auth.repository;
import com.foodzie.auth.domain.OAuthLoginCode;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
public interface OAuthLoginCodeRepository extends JpaRepository<OAuthLoginCode,String>{
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select c from OAuthLoginCode c where c.codeHash=:hash and c.used=false")
 Optional<OAuthLoginCode> lockUnused(@Param("hash") String hash);
}