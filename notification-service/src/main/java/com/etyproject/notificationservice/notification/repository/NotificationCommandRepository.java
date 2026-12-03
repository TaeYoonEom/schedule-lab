package com.etyproject.notificationservice.notification.repository;

import com.etyproject.notificationservice.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface NotificationCommandRepository extends JpaRepository<Notification, UUID> {
    boolean existsByEventId(UUID eventId);

    @Modifying
    @Query("""
            update Notification n
            set n.deletedAt = :deletedAt
            where n.scheduleId = :scheduleId
                and n.deletedAt is null
            """)
    int markDeletedByScheduleId(
            @Param("scheduleId") UUID scheduleId,
            @Param("deletedAt") Instant deletedAt
    );
}
