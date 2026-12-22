package com.foodzie.restaurant.api;
import com.foodzie.common.api.ApiResponse;
import com.foodzie.restaurant.service.BulkRestaurantCsvService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/admin/bulk-import") @RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class BulkRestaurantCsvController {
 private final BulkRestaurantCsvService bulkRestaurants;
 @PostMapping(value="/restaurants-csv",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public ApiResponse<BulkRestaurantCsvService.ImportResult> importRestaurants(@RequestPart("file") @NotNull MultipartFile file){
  return ApiResponse.ok(bulkRestaurants.importRestaurants(file));
 }
}