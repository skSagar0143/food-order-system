package com.foodzie.payment.service;
import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.order.repository.FoodOrderRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.foodzie.payment.api.PaymentDtos.InitiatePaymentResponse;
import com.foodzie.payment.domain.Payment;
import com.foodzie.payment.repository.PaymentRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import java.math.BigDecimal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service @RequiredArgsConstructor @Slf4j
public class PaymentService {
 private final PaymentRepository payments;
 private final FoodOrderRepository orders;
 private final UserAccountRepository users;
 private final ObjectProvider<RazorpayClient> razorpayProvider;
 private final org.springframework.context.ApplicationEventPublisher events;
 @Value("${razorpay.key-id:}") private String keyId;
 @Value("${razorpay.webhook-secret:}") private String webhookSecret;
 @Transactional
 public InitiatePaymentResponse initiate(String email,String orderId){
  var user=users.findByEmailIgnoreCaseAndDeletedAtIsNull(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"User not found"));
  var order=orders.findById(orderId).filter(o->o.getUserId().equals(user.getId())).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
  Payment payment=payments.findByOrderId(orderId).orElseGet(()->payments.save(Payment.builder().orderId(orderId).userId(user.getId()).amount(order.getTotalAmount()).currency(order.getCurrency()).status("CREATED").build()));
  if(payment.getGatewayOrderId()!=null)return new InitiatePaymentResponse(orderId,payment.getGatewayOrderId(),keyId,payment.getAmount(),payment.getCurrency(),email);
  RazorpayClient client=razorpayProvider.getIfAvailable();
  if(client==null||keyId.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Online payments are not configured. Set Razorpay credentials.");
  try{
   JSONObject request=new JSONObject(Map.of("amount",payment.getAmount().movePointRight(2).intValueExact(),"currency",payment.getCurrency(),"receipt","foodzie_"+orderId));
   com.razorpay.Order rzOrder=client.orders.create(request);
   payment.setGatewayOrderId(rzOrder.get("id"));payment.setStatus("PENDING");payments.save(payment);
   return new InitiatePaymentResponse(orderId,payment.getGatewayOrderId(),keyId,payment.getAmount(),payment.getCurrency(),email);
  }catch(Exception e){log.error("Razorpay order creation failed for order {}",orderId,e);throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Payment gateway could not create an order");}
 }
 @Transactional
 public void handleWebhook(String payload,String signature){
  if(webhookSecret==null||webhookSecret.isBlank())throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Payment webhook is not configured");
  try{
   Utils.verifyWebhookSignature(payload,signature,webhookSecret);
   JSONObject body=new JSONObject(payload);JSONObject entity=body.getJSONObject("payload").getJSONObject("payment").getJSONObject("entity");
   String gatewayOrderId=entity.optString("order_id");String gatewayPaymentId=entity.optString("id");
   Payment p=payments.findByGatewayOrderId(gatewayOrderId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found"));
   if("payment.captured".equals(body.optString("event"))){
    p.setStatus("SUCCESS");p.setGatewayPaymentId(gatewayPaymentId);p.setGatewaySignature(signature);
    var order=orders.findById(p.getOrderId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));
    if("AWAITING_PAYMENT".equals(order.getStatus())){order.setStatus("PENDING");orders.save(order);events.publishEvent(new OrderLifecycleEvent(order.getId(),order.getUserId(),order.getRestaurantId(),order.getStatus(),order.getTotalAmount(),java.time.Instant.now()));}
   } else if("payment.failed".equals(body.optString("event"))){
    p.setStatus("FAILED");p.setGatewayPaymentId(gatewayPaymentId);
    var order=orders.findById(p.getOrderId()).orElse(null);if(order!=null&&"AWAITING_PAYMENT".equals(order.getStatus())){order.setStatus("CANCELLED");orders.save(order);}
   }
   payments.save(p);
  }catch(ResponseStatusException e){throw e;}catch(Exception e){log.warn("Invalid payment webhook",e);throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid payment webhook");}
 }
}