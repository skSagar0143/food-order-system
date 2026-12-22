package com.foodzie.order.event;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
@Component @RequiredArgsConstructor @Slf4j
public class OrderEventPublisher {
 private final KafkaTemplate<String,OrderLifecycleEvent> kafka;
 @TransactionalEventListener(phase=TransactionPhase.AFTER_COMMIT)
 public void publish(OrderLifecycleEvent event){
  kafka.send("foodzie.order-lifecycle",event.orderId(),event)
   .whenComplete((result,error)->{if(error!=null)log.error("Failed to publish order lifecycle event {}",event.orderId(),error);else log.debug("Published order lifecycle event {}",event.orderId());});
 }
}