package com.foodzie.notification.repository;
import com.foodzie.notification.domain.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<Notification,String> {
 List<Notification> findTop50ByUserIdOrderByCreatedAtDesc(String userId);
}