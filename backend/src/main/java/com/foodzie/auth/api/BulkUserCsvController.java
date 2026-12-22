package com.foodzie.auth.api;
import com.foodzie.auth.service.BulkUserCsvService;
import com.foodzie.common.api.ApiResponse;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/v1/auth/bulk") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class BulkUserCsvController {
 private final BulkUserCsvService bulkUsers;
 @PostMapping(value="/import-csv",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ApiResponse<BulkUserCsvService.ImportResult> importUsers(@RequestPart("file") @NotNull MultipartFile file){
  return ApiResponse.ok(bulkUsers.importUsers(file));
 }
}