package com.foodzie.admin.api;

import com.foodzie.restaurant.repository.RestaurantRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority('ROLE_ADMIN','ROLE_RESTAURANT')")
public class AdminAnalyticsController {
    private final JdbcTemplate jdbc;
    private final RestaurantRepository restaurants;

    public record EarningsAnalytics(BigDecimal todaysEarnings, long totalOrders, BigDecimal totalEarnings) {}

    @GetMapping("/todays-earnings")
    public EarningsAnalytics todaysEarnings(@AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null && roles.contains("ROLE_ADMIN")) {
            return jdbc.queryForObject("""
                SELECT
                  COALESCE(SUM(CASE WHEN created_at >= CURRENT_DATE
                        AND status NOT IN ('AWAITING_PAYMENT', 'CANCELLED') THEN total_amount ELSE 0 END), 0) AS todays_earnings,
                  COUNT(*) AS total_orders,
                  COALESCE(SUM(CASE WHEN status NOT IN ('AWAITING_PAYMENT', 'CANCELLED')
                        THEN total_amount ELSE 0 END), 0) AS total_earnings
                FROM orders
                """, (rs, rowNum) -> new EarningsAnalytics(
                    rs.getBigDecimal("todays_earnings"), rs.getLong("total_orders"),
                    rs.getBigDecimal("total_earnings")));
        }
        String userId = jwt.getClaimAsString("userId");
        String restaurantId = restaurants.findByOwnerUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurant not found"))
                .getId();
        return jdbc.queryForObject("""
            SELECT
              COALESCE(SUM(CASE WHEN created_at >= CURRENT_DATE
                    AND status NOT IN ('AWAITING_PAYMENT', 'CANCELLED') THEN total_amount ELSE 0 END), 0) AS todays_earnings,
              COUNT(*) AS total_orders,
              COALESCE(SUM(CASE WHEN status NOT IN ('AWAITING_PAYMENT', 'CANCELLED')
                    THEN total_amount ELSE 0 END), 0) AS total_earnings
            FROM orders WHERE restaurant_id = ?
            """, (rs, rowNum) -> new EarningsAnalytics(
                rs.getBigDecimal("todays_earnings"), rs.getLong("total_orders"),
                rs.getBigDecimal("total_earnings")), restaurantId);
    }
}