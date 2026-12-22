package com.foodzie.auth.service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodzie.auth.domain.AuditLog;
import com.foodzie.auth.repository.AuditLogRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor @Slf4j
public class AuditLogService {
 private final AuditLogRepository logs;private final ObjectMapper mapper;
 @Transactional(propagation=Propagation.REQUIRES_NEW)
 public void log(String userId,String actorEmail,String action,String resource,String resourceId,
                 String ipAddress,String userAgent,String status,Map<String,Object> details){
  try{
   String json=details==null||details.isEmpty()?"{}":mapper.writeValueAsString(details);
   logs.save(AuditLog.builder().userId(userId).actorEmail(actorEmail).action(action).resource(resource)
    .resourceId(resourceId).ipAddress(ipAddress).userAgent(userAgent).status(status).details(json).build());
  }catch(Exception ex){log.warn("Audit log write failed for action {}",action,ex);}
 }
}