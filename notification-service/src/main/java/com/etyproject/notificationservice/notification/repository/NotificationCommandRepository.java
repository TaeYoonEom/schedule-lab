package com.etyproject.notificationservice.notification.repository;

import com.etyproject.notificationservice.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationCommandRepository extends JpaRepository<Notification, UUID> {
    boolean existsByEventId(UUID eventId);
}
