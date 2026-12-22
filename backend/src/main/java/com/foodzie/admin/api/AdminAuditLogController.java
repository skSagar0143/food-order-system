package com.foodzie.admin.api;
import com.foodzie.auth.domain.AuditLog;
import com.foodzie.auth.repository.AuditLogRepository;
import com.foodzie.common.api.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/admin/audit-logs") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminAuditLogController {
 private final AuditLogRepository logs;
 @GetMapping
 public ApiResponse<Page<AuditLog>> list(@RequestParam(required=false) String userId,
  @RequestParam(required=false) String action,@RequestParam(defaultValue="0") int page,
  @RequestParam(defaultValue="50") int size){
  if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid page or size");
  var pageable=PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"));
  Page<AuditLog> result;
  if(userId!=null&&!userId.isBlank()&&action!=null&&!action.isBlank())result=logs.findAllByUserIdAndActionIgnoreCaseOrderByCreatedAtDesc(userId,action,pageable);
  else if(userId!=null&&!userId.isBlank())result=logs.findAllByUserIdOrderByCreatedAtDesc(userId,pageable);
  else if(action!=null&&!action.isBlank())result=logs.findAllByActionIgnoreCaseOrderByCreatedAtDesc(action,pageable);
  else result=logs.findAllByOrderByCreatedAtDesc(pageable);
  return ApiResponse.ok(result);
 }
}