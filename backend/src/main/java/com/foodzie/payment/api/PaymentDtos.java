package com.foodzie.payment.api;
import java.math.BigDecimal;
public final class PaymentDtos {
 private PaymentDtos(){}
 public record InitiatePaymentRequest(String orderId){}
 public record InitiatePaymentResponse(String razorpayOrderId,BigDecimal amount,String currency,String keyId){}
}