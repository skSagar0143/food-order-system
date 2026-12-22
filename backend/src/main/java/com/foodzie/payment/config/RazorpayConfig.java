package com.foodzie.payment.config;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class RazorpayConfig {
 @Bean
 @ConditionalOnProperty(prefix="razorpay",name={"key-id","key-secret"})
 RazorpayClient razorpayClient(@Value("${razorpay.key-id}") String keyId,@Value("${razorpay.key-secret}") String keySecret)throws RazorpayException {
  return new RazorpayClient(keyId,keySecret);
 }
}