package com.foodzie.delivery.service;

import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class DriverHistoryService {
    private final UserAccountRepository users;
    private final DeliveryPartnerRepository drivers;
    private final JdbcTemplate jdbc;

    public record DeliveryRecord(String orderId, String restaurantName, String pickupAddress,
                                 String deliveryAddress, BigDecimal payoutAmount,
                                 String deliveryStatus, Instant completedAt) {}
    public record EarningsSummary(BigDecimal totalEarnings, long totalDeliveries,
                                  long activeDeliveries, BigDecimal todaysEarnings) {}
    public record ActiveDelivery(String orderId, String restaurantName, String pickupAddress,
                                 String deliveryAddress, String status) {}

    @Transactional(readOnly = true)
    public List<DeliveryRecord> history(String email, int limit) {
        var driver = driver(email);
        return jdbc.query("""
            SELECT order_id, restaurant_name, pickup_address, delivery_address,
                   payout_amount, delivery_status, completed_at
            FROM delivery_history WHERE driver_id = ?
            ORDER BY completed_at DESC LIMIT ?
            """, (rs, row) -> new DeliveryRecord(
                rs.getString("order_id"), rs.getString("restaurant_name"),
                rs.getString("pickup_address"), rs.getString("delivery_address"),
                rs.getBigDecimal("payout_amount"), rs.getString("delivery_status"),
                rs.getTimestamp("completed_at") == null ? null : rs.getTimestamp("completed_at").toInstant()
            ), driver.getUserId(), limit);
    }

    @Transactional(readOnly = true)
    public ActiveDelivery activeDelivery(String email) {
        var driver = driver(email);
        List<ActiveDelivery> active = jdbc.query("""
            SELECT o.id AS order_id, r.name AS restaurant_name,
                   r.address_text AS pickup_address, a.address_line AS delivery_address,
                   o.status AS status
            FROM orders o
            JOIN restaurants r ON r.id = o.restaurant_id
            JOIN user_addresses a ON a.id = o.delivery_address_id
            WHERE o.driver_user_id = ?
              AND o.status IN ('DRIVER_ASSIGNED', 'OUT_FOR_DELIVERY')
            ORDER BY o.updated_at DESC
            LIMIT 1
            """, (rs, row) -> new ActiveDelivery(rs.getString("order_id"),
                rs.getString("restaurant_name"), rs.getString("pickup_address"),
                rs.getString("delivery_address"), rs.getString("status")), driver.getUserId());
        return active.isEmpty() ? null : active.get(0);
    }

    @Transactional(readOnly = true)
    public EarningsSummary earnings(String email) {
        var driver = driver(email);
        return jdbc.query("""
            SELECT total_earnings, total_deliveries, active_deliveries, todays_earnings
            FROM driver_earnings WHERE driver_id = ?
            """, rs -> rs.next()
                ? new EarningsSummary(rs.getBigDecimal("total_earnings"), rs.getLong("total_deliveries"),
                    rs.getLong("active_deliveries"), rs.getBigDecimal("todays_earnings"))
                : new EarningsSummary(BigDecimal.ZERO, 0, 0, BigDecimal.ZERO), driver.getUserId());
    }

    private com.foodzie.delivery.domain.DeliveryPartner driver(String email) {
        var user = users.findByEmailIgnoreCaseAndDeletedAtIsNull(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return drivers.findByUserId(user.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Driver profile not found"));
    }
}
