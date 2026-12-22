package com.foodzie.payment.api;
import java.math.BigDecimal;
public final class PaymentDtos {
 private PaymentDtos(){}
 public record InitiatePaymentRequest(String orderId){}
 public record InitiatePaymentResponse(String orderId,String razorpayOrderId,String merchantKey,BigDecimal amount,String currency,String userEmail){}
}