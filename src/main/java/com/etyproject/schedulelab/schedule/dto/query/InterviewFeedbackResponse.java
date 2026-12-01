package com.etyproject.schedulelab.schedule.dto.query;

import com.etyproject.schedulelab.schedule.domain.Schedule;

import java.util.UUID;

public record InterviewFeedbackResponse(
        UUID id,
        String title,
        String interviewFeedback
) {
    public static InterviewFeedbackResponse from(
            Schedule schedule
    ) {
        return new InterviewFeedbackResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getInterviewFeedback()
        );
    }
}
