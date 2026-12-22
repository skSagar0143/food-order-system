package com.foodzie.auth.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.domain.UserStatus;
import com.foodzie.auth.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {
 @Mock UserAccountRepository users;
 @Mock PasswordEncoder encoder;
 @InjectMocks RegistrationService registration;
 @Test void publicRegistrationAlwaysCreatesCustomerRole(){
  when(users.existsByEmailIgnoreCase("person@example.com")).thenReturn(false);
  when(users.existsByUsernameIgnoreCase("person")).thenReturn(false);
  when(encoder.encode("StrongPassword123!")).thenReturn("bcrypt-hash");
  when(users.save(any(UserAccount.class))).thenAnswer(invocation->invocation.getArgument(0));
  UserAccount saved=registration.registerCustomer("person@example.com","person","Person Example","StrongPassword123!");
  assertEquals(UserRole.ROLE_USER,saved.getRole());
  assertEquals(UserStatus.ACTIVE,saved.getStatus());
  assertEquals("bcrypt-hash",saved.getPasswordHash());
  verify(users).save(any(UserAccount.class));
 }
 @Test void duplicateEmailIsRejected(){
  when(users.existsByEmailIgnoreCase("person@example.com")).thenReturn(true);
  assertThrows(IllegalArgumentException.class,()->registration.registerCustomer("person@example.com","person","Person Example","StrongPassword123!"));
  verify(users,never()).save(any());
 }
}
