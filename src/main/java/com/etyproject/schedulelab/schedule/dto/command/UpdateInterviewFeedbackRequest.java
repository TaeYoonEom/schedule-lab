package com.etyproject.schedulelab.schedule.dto.command;

import jakarta.validation.constraints.NotBlank;

public record UpdateInterviewFeedbackRequest(
        @NotBlank
        String interviewFeedback
) {
}
