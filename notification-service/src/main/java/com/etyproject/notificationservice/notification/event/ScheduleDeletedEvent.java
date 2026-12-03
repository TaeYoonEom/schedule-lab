package com.etyproject.notificationservice.notification.event;

import java.util.UUID;

public record ScheduleDeletedEvent(
        UUID eventId,
        UUID scheduleId
) {
}
