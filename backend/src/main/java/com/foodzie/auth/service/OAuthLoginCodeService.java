package com.foodzie.auth.service;
import com.foodzie.auth.api.AuthDtos.AuthResponse;
import com.foodzie.auth.domain.OAuthLoginCode;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.repository.OAuthLoginCodeRepository;
import com.foodzie.auth.repository.UserAccountRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor
public class OAuthLoginCodeService {
 private static final SecureRandom RANDOM=new SecureRandom();
 private final OAuthLoginCodeRepository codes;
 private final TokenService tokens;
 private final UserAccountRepository users;
 @Transactional
 public String issue(UserAccount user){
  byte[] bytes=new byte[32];RANDOM.nextBytes(bytes);
  String raw=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  codes.save(OAuthLoginCode.builder().userId(user.getId()).codeHash(tokens.hash(raw))
   .expiresAt(Instant.now().plusSeconds(90)).build());
  return raw;
 }
 @Transactional
 public AuthResponse exchange(String rawCode,String userAgent,String ip){
  if(rawCode==null||rawCode.isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"OAuth code is required");
  OAuthLoginCode code=codes.lockUnused(tokens.hash(rawCode))
   .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"OAuth code is invalid or already used"));
  if(code.getExpiresAt().isBefore(Instant.now())){
   code.setUsed(true);throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"OAuth code expired");
  }
  code.setUsed(true);
  UserAccount user=users.findById(code.getUserId()).filter(UserAccount::isActive)
   .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"OAuth account is no longer active"));
  return tokens.issue(user,userAgent,ip);
 }
}