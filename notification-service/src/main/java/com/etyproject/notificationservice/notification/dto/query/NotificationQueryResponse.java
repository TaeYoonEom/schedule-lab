package com.etyproject.notificationservice.notification.dto.query;

import com.etyproject.notificationservice.notification.domain.Notification;

import java.time.Instant;
import java.util.UUID;

public record NotificationQueryResponse(
        UUID Id,
        UUID scheduleId,
        String message,
        Instant createdAt
) {
    public static NotificationQueryResponse from(
            Notification notification
    ) {
        return new NotificationQueryResponse(
                notification.getId(),
                notification.getScheduleId(),
                notification.getMessage(),
                notification.getCreatedAt()
        );
    }
}
