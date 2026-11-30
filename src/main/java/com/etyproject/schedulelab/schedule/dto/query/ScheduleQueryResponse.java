package com.etyproject.schedulelab.schedule.dto.query;

import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ScheduleQueryResponse(
        UUID id,
        ScheduleType type,
        String title,
        LocalDate startDate,
        LocalTime startTime,
        Boolean completed,
        String companyName
) {
    public static ScheduleQueryResponse from(
            Schedule schedule
    ){
        return new ScheduleQueryResponse(
                schedule.getId(),
                schedule.getType(),
                schedule.getTitle(),
                schedule.getStartDate(),
                schedule.getStartTime(),
                schedule.isCompleted(),
                schedule.getCompanyName()
        );
    }
}
