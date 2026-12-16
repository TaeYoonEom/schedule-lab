package com.etyproject.schedulelab.schedule.event;

import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;

import java.time.LocalDate;
import java.util.UUID;

public record ScheduleCreatedEvent(
        UUID eventId,
        UUID scheduleId,
        ScheduleType type,
        LocalDate startDate
) {
    public static ScheduleCreatedEvent from(Schedule schedule) {
        return new ScheduleCreatedEvent(
                UUID.randomUUID(),
                schedule.getId(),
                schedule.getType(),
                schedule.getStartDate()
        );
    }
}
