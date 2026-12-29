package com.etyproject.schedulelab.routine.dto.query;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;

import java.time.LocalDate;
import java.util.UUID;

public record DailyRoutineQueryResponse(
        UUID id,
        String title,
        boolean enabled,
        LocalDate startDate,
        LocalDate endDate
) {
    public static DailyRoutineQueryResponse from(
            DailyRoutine dailyRoutine
    ) {
        return new DailyRoutineQueryResponse(
                dailyRoutine.getId(),
                dailyRoutine.getTitle(),
                dailyRoutine.isEnabled(),
                dailyRoutine.getStartDate(),
                dailyRoutine.getEndDate()
        );
    }
}
