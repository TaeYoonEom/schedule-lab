package com.etyproject.schedulelab.routine.dto.command;

import jakarta.validation.constraints.NotNull;

public record UpdateDailyRoutineEnabledRequest(
        @NotNull
        Boolean enabled
) {
}
