package com.foodzie.auth.repository;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.UserRole;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserAccountRepository extends JpaRepository<UserAccount,String> {
 Optional<UserAccount> findByEmailIgnoreCase(String email);
 Optional<UserAccount> findByUsernameIgnoreCase(String username);
 Optional<UserAccount> findByPasswordResetToken(String token);
 boolean existsByEmailIgnoreCase(String email);
 boolean existsByUsernameIgnoreCase(String username);
 Optional<UserAccount> findByEmailIgnoreCaseAndDeletedAtIsNull(String email);
 Page<UserAccount> findAllByDeletedAtIsNull(Pageable pageable);
 Page<UserAccount> findAllByRoleAndDeletedAtIsNull(UserRole role,Pageable pageable);
}