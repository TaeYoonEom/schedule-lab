package com.etyproject.schedulelab.routine.dto.query;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;

import java.time.LocalDate;
import java.util.UUID;

public record DailyRoutineTodayResponse(
        UUID id,
        String title,
        boolean enabled,
        LocalDate startDate,
        LocalDate endDate,
        boolean completed
) {
    public static DailyRoutineTodayResponse from(
            DailyRoutine dailyRoutine,
            boolean completed
    ) {
        return new DailyRoutineTodayResponse(
                dailyRoutine.getId(),
                dailyRoutine.getTitle(),
                dailyRoutine.isEnabled(),
                dailyRoutine.getStartDate(),
                dailyRoutine.getEndDate(),
                completed
        );
    }
}
