package com.foodzie.order.event;
import java.math.BigDecimal;
import java.time.Instant;
public record OrderLifecycleEvent(String orderId,String userId,String restaurantId,String status,BigDecimal totalAmount,Instant occurredAt) {}