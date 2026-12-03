package com.etyproject.schedulelab.schedule.event;

import com.etyproject.schedulelab.schedule.domain.Schedule;

import java.util.UUID;

public record ScheduleDeletedEvent(
        UUID eventId,
        UUID scheduleId
) {
    public static ScheduleDeletedEvent from(Schedule schedule) {
        return new ScheduleDeletedEvent(
                UUID.randomUUID(),
                schedule.getId()
        );
    }
}
