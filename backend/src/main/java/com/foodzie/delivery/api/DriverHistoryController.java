package com.foodzie.delivery.api;

import com.foodzie.common.api.ApiResponse;
import com.foodzie.delivery.service.DriverHistoryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/drivers/me")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_DRIVER')")
public class DriverHistoryController {
    private final DriverHistoryService history;

    @GetMapping("/history")
    public ApiResponse<List<DriverHistoryService.DeliveryRecord>> history(
            @AuthenticationPrincipal Jwt jwt, @RequestParam(defaultValue = "30") int limit) {
        if (limit < 1 || limit > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit must be between 1 and 100");
        return ApiResponse.ok(history.history(jwt.getClaimAsString("email"), limit));
    }

    @GetMapping("/active-delivery")
    public ApiResponse<DriverHistoryService.ActiveDelivery> activeDelivery(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(history.activeDelivery(jwt.getClaimAsString("email")));
    }

    @GetMapping("/earnings")
    public ApiResponse<DriverHistoryService.EarningsSummary> earnings(@AuthenticationPrincipal Jwt jwt) {
        return ApiResponse.ok(history.earnings(jwt.getClaimAsString("email")));
    }
}
