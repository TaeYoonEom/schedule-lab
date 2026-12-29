package com.etyproject.schedulelab.routine.dto.command;

import jakarta.validation.constraints.NotNull;

public record UpdateDailyRoutineCompletionRequest(
        @NotNull
        Boolean completed
) {
}
