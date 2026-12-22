package com.foodzie.restaurant.api;

import com.foodzie.common.api.ApiResponse;
import com.foodzie.restaurant.service.MenuCsvService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin/restaurants/{restaurantId}/menu")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
public class MenuCsvController {
    private final MenuCsvService csv;

    @PostMapping(value="/import", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<MenuCsvService.ImportResult> importCsv(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String restaurantId,
            @RequestPart("file") MultipartFile file) {
        return ApiResponse.ok(csv.importMenu(restaurantId, jwt.getClaimAsString("email"), file));
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv(
            @AuthenticationPrincipal Jwt jwt, @PathVariable String restaurantId) {
        byte[] bytes = csv.exportMenu(restaurantId, jwt.getClaimAsString("email"));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"restaurant-" + restaurantId + "-menu.csv\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(bytes);
    }
}