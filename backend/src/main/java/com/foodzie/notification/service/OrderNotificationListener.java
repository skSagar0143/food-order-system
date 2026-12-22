package com.foodzie.notification.service;

import com.foodzie.auth.repository.UserAccountRepository;
import com.foodzie.notification.domain.Notification;
import com.foodzie.notification.repository.NotificationRepository;
import com.foodzie.order.event.OrderLifecycleEvent;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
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
    private final PushNotificationService pushNotifications;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Value("${spring.mail.host:}") private String mailHost;
    @Value("${spring.mail.username:}") private String mailFrom;
    @Value("${twilio.account-sid:}") private String twilioAccountSid;
    @Value("${twilio.auth-token:}") private String twilioAuthToken;
    @Value("${twilio.from-number:}") private String twilioFromNumber;

    @KafkaListener(topics = "foodzie.order-lifecycle", groupId = "foodzie-notifications")
    public void onOrderEvent(OrderLifecycleEvent event) {
        String message = "Your order " + event.orderId() + " is now " + event.status() + ".";
        notifications.save(Notification.builder().userId(event.userId())
                .notificationType("ORDER_UPDATE").channel("IN_APP").title("Order update")
                .message(message).status("CREATED").build());
        var user = users.findById(event.userId()).orElse(null);
        sendEmailIfConfigured(event, user, message);
        sendSmsIfConfigured(event, user, message);
        sendPushIfConfigured(event, message);
        log.info("Stored order notification for user {}", event.userId());
    }

    private void sendEmailIfConfigured(OrderLifecycleEvent event, com.foodzie.auth.domain.UserAccount user,
                                       String message) {
        if (mailHost == null || mailHost.isBlank()) return;
        JavaMailSender sender = mailSenders.getIfAvailable();
        if (user == null || user.getEmail() == null || user.getEmail().isBlank() || sender == null) {
            log.warn("Email notification skipped for order {} because recipient or sender is unavailable", event.orderId());
            return;
        }
        Notification record = notifications.save(Notification.builder().userId(event.userId())
                .notificationType("ORDER_UPDATE").channel("EMAIL").title("Foodzie order update")
                .message(message).status("QUEUED").build());
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(user.getEmail());
            if (mailFrom != null && !mailFrom.isBlank()) mail.setFrom(mailFrom);
            mail.setSubject("Foodzie order update");
            mail.setText(message);
            sender.send(mail);
            record.setStatus("SENT");
            record.setDeliveredAt(Instant.now());
        } catch (RuntimeException ex) {
            record.setStatus("FAILED");
            log.error("Email delivery failed for order {} and user {}", event.orderId(), event.userId(), ex);
        }
        notifications.save(record);
    }


    private void sendPushIfConfigured(OrderLifecycleEvent event, String message) {
        int sent = pushNotifications.sendToUser(event.userId(), "Foodzie order update", message);
        if (sent > 0) {
            notifications.save(Notification.builder().userId(event.userId())
                    .notificationType("ORDER_UPDATE").channel("PUSH")
                    .title("Foodzie order update").message(message)
                    .status("SENT").deliveredAt(Instant.now()).build());
        }
    }

    private void sendSmsIfConfigured(OrderLifecycleEvent event, com.foodzie.auth.domain.UserAccount user,
                                    String message) {
        if (twilioAccountSid == null || twilioAccountSid.isBlank()
                || twilioAuthToken == null || twilioAuthToken.isBlank()
                || twilioFromNumber == null || twilioFromNumber.isBlank()) return;
        if (user == null || user.getPhoneNumber() == null || !user.getPhoneNumber().matches("^\\+[1-9]\\d{7,14}$")) {
            log.warn("SMS skipped for order {} because user {} has no valid E.164 phone number",
                    event.orderId(), event.userId());
            return;
        }
        Notification record = notifications.save(Notification.builder().userId(event.userId())
                .notificationType("ORDER_UPDATE").channel("SMS").title("Foodzie order update")
                .message(message).status("QUEUED").build());
        try {
            String form = "To=" + encode(user.getPhoneNumber())
                    + "&From=" + encode(twilioFromNumber)
                    + "&Body=" + encode(message);
            String credentials = Base64.getEncoder().encodeToString(
                    (twilioAccountSid + ":" + twilioAuthToken).getBytes(StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.twilio.com/2010-04-01/Accounts/"
                            + twilioAccountSid + "/Messages.json"))
                    .timeout(Duration.ofSeconds(20))
                    .header("Authorization", "Basic " + credentials)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(form)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                record.setStatus("SENT");
                record.setDeliveredAt(Instant.now());
            } else {
                record.setStatus("FAILED");
                log.warn("Twilio rejected SMS for order {} with HTTP {}", event.orderId(), response.statusCode());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            record.setStatus("FAILED");
            log.warn("SMS delivery interrupted for order {}", event.orderId());
        } catch (Exception ex) {
            record.setStatus("FAILED");
            log.error("SMS delivery failed for order {}", event.orderId(), ex);
        }
        notifications.save(record);
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}