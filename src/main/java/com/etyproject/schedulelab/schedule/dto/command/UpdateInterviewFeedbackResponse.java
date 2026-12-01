package com.etyproject.schedulelab.schedule.dto.command;

import java.util.UUID;

public record UpdateInterviewFeedbackResponse(
        UUID id,
        String title,
        String interviewFeedback
) {
}
