package com.foodzie.order.api;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
public final class OrderDtos {
 private OrderDtos(){}
 public record OrderItemRequest(String menuItemId,String itemName,Integer quantity,BigDecimal price){}
 public record CreateOrderRequest(String restaurantId,Long deliveryAddressId,List<OrderItemRequest> items,String notes){}
 public record UpdateOrderStatusRequest(String status){}
 public record OrderItemResponse(String menuItemId,String itemName,Integer quantity,BigDecimal price){}
 public record OrderResponse(String id,String orderId,String restaurantId,String userEmail,String status,BigDecimal totalAmount,String currency,List<OrderItemResponse> items,Instant createdAt){}
}