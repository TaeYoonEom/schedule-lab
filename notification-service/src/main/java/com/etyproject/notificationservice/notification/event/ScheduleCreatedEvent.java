package com.etyproject.notificationservice.notification.event;

import java.util.UUID;

public record ScheduleCreatedEvent(
        UUID eventId,
        UUID scheduleId,
        String type
) {
}
