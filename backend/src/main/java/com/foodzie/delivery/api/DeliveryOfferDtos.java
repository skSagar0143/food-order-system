package com.foodzie.delivery.api;
import java.math.BigDecimal;
public final class DeliveryOfferDtos {
 private DeliveryOfferDtos(){}
 public record DeliveryOffer(String orderId,String restaurantId,String restaurantName,String pickupLocation,String deliveryLocation,BigDecimal estimatedPayout,int expiresIn){}
 public record AcceptOfferRequest(String driverId){}
}