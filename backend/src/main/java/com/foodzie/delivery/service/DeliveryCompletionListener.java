package com.foodzie.delivery.service;

import com.foodzie.delivery.repository.DeliveryPartnerRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.restaurant.repository.RestaurantRepository;
import com.foodzie.user.repository.UserAddressRepository;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeliveryCompletionListener {
    private final FoodOrderRepository orders;
    private final DeliveryPartnerRepository drivers;
    private final RestaurantRepository restaurants;
    private final UserAddressRepository addresses;
    private final JdbcTemplate jdbc;

    @Value("${app.delivery.driver-payout-ratio:0.80}")
    private java.math.BigDecimal payoutRatio;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void onOrderLifecycle(OrderLifecycleEvent event) {
        if (!"DELIVERED".equals(event.status())) return;
        var order = orders.findById(event.orderId()).orElse(null);
        if (order == null || order.getDriverUserId() == null) return;
        var restaurant = restaurants.findById(order.getRestaurantId()).orElse(null);
        var address = addresses.findById(order.getDeliveryAddressId()).orElse(null);
        if (restaurant == null || address == null) {
            log.error("Cannot create delivery history for order {}: restaurant or address missing", order.getId());
            return;
        }
        var payout = order.getDeliveryFee().multiply(payoutRatio).setScale(2, RoundingMode.HALF_UP);
        int inserted = jdbc.update("""
            INSERT IGNORE INTO delivery_history
            (id, driver_id, order_id, restaurant_id, restaurant_name, pickup_address,
             delivery_address, payout_amount, delivery_status, created_at, completed_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'DELIVERED', ?, ?, ?)
            """, UUID.randomUUID().toString(), order.getDriverUserId(), order.getId(),
            restaurant.getId(), restaurant.getName(), restaurant.getAddressText(),
            address.getAddressLine(), payout, order.getCreatedAt(), event.occurredAt(), event.occurredAt());
        if (inserted == 0) return; // webhook/event retries must not double-credit a delivery
        jdbc.update("""
            INSERT INTO driver_earnings
            (id, driver_id, total_earnings, total_deliveries, active_deliveries,
             todays_earnings, last_earnings_date, created_at, updated_at)
            VALUES (?, ?, ?, 1, 0, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
              total_earnings = total_earnings + VALUES(total_earnings),
              total_deliveries = total_deliveries + 1,
              active_deliveries = GREATEST(active_deliveries - 1, 0),
              todays_earnings = IF(last_earnings_date = VALUES(last_earnings_date),
                                   todays_earnings + VALUES(todays_earnings), VALUES(todays_earnings)),
              last_earnings_date = VALUES(last_earnings_date),
              updated_at = VALUES(updated_at)
            """, UUID.randomUUID().toString(), order.getDriverUserId(), payout, payout,
            LocalDate.now(), event.occurredAt(), event.occurredAt());
        drivers.findByUserId(order.getDriverUserId()).ifPresent(driver -> {
            driver.setCurrentStatus("IDLE");
            drivers.save(driver);
        });
        log.info("Recorded completed delivery {} for driver {}", order.getId(), order.getDriverUserId());
    }
}
