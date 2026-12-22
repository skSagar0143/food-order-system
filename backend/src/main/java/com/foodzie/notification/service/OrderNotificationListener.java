package com.foodzie.notification.service;

import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.notification.domain.Notification;
import com.foodzie.notification.repository.NotificationRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderNotificationListener {
    private final NotificationRepository notifications;
    private final UserAccountRepository users;
    private final ObjectProvider<JavaMailSender> mailSenders;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    @KafkaListener(topics = "foodzie.order-lifecycle", groupId = "foodzie-notifications")
    public void onOrderEvent(OrderLifecycleEvent event) {
        String message = "Your order " + event.orderId() + " is now " + event.status() + ".";

        notifications.save(Notification.builder()
                .userId(event.userId())
                .notificationType("ORDER_UPDATE")
                .channel("IN_APP")
                .title("Order update")
                .message(message)
                .status("CREATED")
                .build());

        sendEmailIfConfigured(event, message);
        log.info("Stored order notification for user {}", event.userId());
    }

    private void sendEmailIfConfigured(OrderLifecycleEvent event, String message) {
        if (mailHost == null || mailHost.isBlank()) {
            log.debug("Email delivery is disabled; MAIL_HOST is not configured");
            return;
        }

        var user = users.findById(event.userId()).orElse(null);
        JavaMailSender sender = mailSenders.getIfAvailable();
        if (user == null || user.getEmail() == null || user.getEmail().isBlank() || sender == null) {
            log.warn("Email notification skipped for order {} because recipient or mail sender is unavailable",
                    event.orderId());
            return;
        }

        Notification emailNotification = notifications.save(Notification.builder()
                .userId(event.userId())
                .notificationType("ORDER_UPDATE")
                .channel("EMAIL")
                .title("Foodzie order update")
                .message(message)
                .status("QUEUED")
                .build());

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(user.getEmail());
            if (mailFrom != null && !mailFrom.isBlank()) {
                mail.setFrom(mailFrom);
            }
            mail.setSubject("Foodzie order update");
            mail.setText(message);
            sender.send(mail);

            emailNotification.setStatus("SENT");
            emailNotification.setDeliveredAt(Instant.now());
        } catch (RuntimeException ex) {
            emailNotification.setStatus("FAILED");
            log.error("Email delivery failed for order {} and user {}",
                    event.orderId(), event.userId(), ex);
        }
        notifications.save(emailNotification);
    }
}