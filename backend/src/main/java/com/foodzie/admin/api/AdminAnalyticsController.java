package com.foodzie.admin.api;

import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_ADMIN')")
public class AdminAnalyticsController {
    private final JdbcTemplate jdbc;

    public record EarningsAnalytics(BigDecimal todaysEarnings, long totalOrders, BigDecimal totalEarnings) {}

    @GetMapping("/todays-earnings")
    public EarningsAnalytics todaysEarnings() {
        return jdbc.queryForObject("""
            SELECT
              COALESCE(SUM(CASE WHEN created_at >= CURRENT_DATE
                    AND status NOT IN ('AWAITING_PAYMENT', 'CANCELLED') THEN total_amount ELSE 0 END), 0) AS todays_earnings,
              COUNT(*) AS total_orders,
              COALESCE(SUM(CASE WHEN status NOT IN ('AWAITING_PAYMENT', 'CANCELLED')
                    THEN total_amount ELSE 0 END), 0) AS total_earnings
            FROM orders
            """, (rs, rowNum) -> new EarningsAnalytics(
                rs.getBigDecimal("todays_earnings"),
                rs.getLong("total_orders"),
                rs.getBigDecimal("total_earnings")
            ));
    }
}
