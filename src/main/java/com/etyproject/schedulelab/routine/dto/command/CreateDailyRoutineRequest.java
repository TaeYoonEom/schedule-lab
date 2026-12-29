package com.etyproject.schedulelab.routine.dto.command;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record CreateDailyRoutineRequest(
        @NotBlank
        String title,

        LocalDate startDate,
        LocalDate endDate
) {
}
