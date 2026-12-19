package com.etyproject.notificationservice.notification.event;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduleCreatedEvent(
        UUID eventId,
        UUID scheduleId,
        String type,
        LocalDate startDate
) {
}
