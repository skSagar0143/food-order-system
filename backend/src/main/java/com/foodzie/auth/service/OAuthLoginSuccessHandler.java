package com.foodzie.auth.service;
import com.foodzie.auth.domain.UserAccount;
import com.foodzie.auth.domain.OAuthConnection;
import com.foodzie.auth.repository.OAuthConnectionRepository;
import com.foodzie.auth.domain.UserRole;
import com.foodzie.auth.domain.UserStatus;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.auth.service.AuditLogService;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
@Slf4j
public class OAuthLoginSuccessHandler implements AuthenticationSuccessHandler {
 private final UserAccountRepository users;
 private final OAuthConnectionRepository oauthConnections;
 private final AuditLogService audit;
 private final PasswordEncoder passwordEncoder;
 private final OAuthLoginCodeService codes;
 private final OAuth2AuthorizedClientService clients;
 private final HttpClient http=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
 @Value("${app.frontend-base-url:http://localhost:3001}") private String frontendBaseUrl;

 @Override
 public void onAuthenticationSuccess(HttpServletRequest request,HttpServletResponse response,Authentication authentication)
  throws java.io.IOException {
  try {
   OAuth2AuthenticationToken oauth=(OAuth2AuthenticationToken)authentication;
   OAuth2User principal=oauth.getPrincipal();
   String provider=oauth.getAuthorizedClientRegistrationId();
   String email=providerEmail(oauth,principal);
   if(email==null||email.isBlank())throw new IllegalStateException("Provider did not return a verified email");
   if("google".equals(provider)&&!Boolean.TRUE.equals(principal.getAttribute("email_verified")))
    throw new IllegalStateException("Google email is not verified");
   String fullName=principal.getAttribute("name");
   if(fullName==null||fullName.isBlank())fullName=principal.getAttribute("login");
   if(fullName==null||fullName.isBlank())fullName=email.substring(0,email.indexOf('@'));
   final String resolvedName=fullName;
   String providerUserId=providerUserId(principal);
   OAuthConnection connection=oauthConnections.findByProviderAndProviderUserId(provider,providerUserId).orElse(null);
   UserAccount user;
   if(connection!=null){
    user=users.findById(connection.getUserId()).orElseThrow(()->new IllegalStateException("Linked account no longer exists"));
    connection.setProviderEmail(email);oauthConnections.save(connection);
   }else{
    user=users.findByEmailIgnoreCase(email).orElseGet(()->createUser(email,resolvedName,provider,principal));
    oauthConnections.save(OAuthConnection.builder().userId(user.getId()).provider(provider)
     .providerUserId(providerUserId).providerEmail(email).build());
   }
   if(!user.isActive())throw new IllegalStateException("Account is not active");
   user.setEmailVerified(true);user.setLastLoginAt(Instant.now());users.save(user);
   audit.log(user.getId(),user.getEmail(),"OAUTH_LOGIN","USER",user.getId(),
    request.getRemoteAddr(),request.getHeader("User-Agent"),"SUCCESS",java.util.Map.of("provider",provider));
   String code=codes.issue(user);
   String location=frontendBaseUrl.replaceAll("/+$","")+"/auth/callback#code="
    +URLEncoder.encode(code,StandardCharsets.UTF_8);
   response.sendRedirect(location);
  } catch(Exception ex) {
   log.warn("OAuth sign-in could not be completed: {}",ex.getMessage());
   response.sendRedirect(frontendBaseUrl.replaceAll("/+$","")+"/login?error=oauth_sign_in_failed");
  }
 }

 private String providerEmail(OAuth2AuthenticationToken oauth,OAuth2User principal)throws Exception {
  if(!"github".equals(oauth.getAuthorizedClientRegistrationId())) {
   String email=principal.getAttribute("email");
   return email==null?null:email.trim().toLowerCase(Locale.ROOT);
  }
  OAuth2AuthorizedClient client=clients.loadAuthorizedClient("github",oauth.getName());
  if(client==null)return null;
  HttpRequest req=HttpRequest.newBuilder().uri(URI.create("https://api.github.com/user/emails"))
   .timeout(Duration.ofSeconds(15)).header("Authorization","Bearer "+client.getAccessToken().getTokenValue())
   .header("Accept","application/vnd.github+json").header("X-GitHub-Api-Version","2022-11-28").GET().build();
  HttpResponse<String> res=http.send(req,HttpResponse.BodyHandlers.ofString());
  if(res.statusCode()!=200)return null;
  JSONArray emails=new JSONArray(res.body());
  for(int i=0;i<emails.length();i++) {
   JSONObject item=emails.getJSONObject(i);
   if(item.optBoolean("primary")&&item.optBoolean("verified"))
    return item.optString("email").trim().toLowerCase(Locale.ROOT);
  }
  return null;
 }

 private String providerUserId(OAuth2User principal) {
  Object id=principal.getAttribute("sub");
  if(id==null)id=principal.getAttribute("id");
  if(id==null)id=principal.getAttribute("login");
  if(id==null)throw new IllegalStateException("OAuth provider user ID is missing");
  return String.valueOf(id);
 }

 private UserAccount createUser(String email,String fullName,String provider,OAuth2User principal) {
  String id=providerUserId(principal);
  String base=(provider+"_"+String.valueOf(id)).toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]","_");
  if(base.length()>70)base=base.substring(0,70);
  String username=base;
  while(users.existsByUsernameIgnoreCase(username))username=base+"_"+UUID.randomUUID().toString().substring(0,6);
  byte[] random=new byte[48];new SecureRandom().nextBytes(random);
  String unusablePassword=Base64.getUrlEncoder().withoutPadding().encodeToString(random);
  return users.save(UserAccount.builder().email(email).username(username).fullName(fullName)
   .passwordHash(passwordEncoder.encode(unusablePassword)).role(UserRole.ROLE_USER)
   .status(UserStatus.ACTIVE).emailVerified(true).build());
 }
}