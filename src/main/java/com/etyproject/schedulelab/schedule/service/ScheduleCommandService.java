package com.etyproject.schedulelab.schedule.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.dto.command.CreateScheduleRequest;
import com.etyproject.schedulelab.schedule.dto.command.UpdateInterviewFeedbackResponse;
import com.etyproject.schedulelab.schedule.event.ScheduleCreatedEvent;
import com.etyproject.schedulelab.schedule.event.ScheduleDeletedEvent;
import com.etyproject.schedulelab.schedule.exception.ScheduleErrorCode;
import com.etyproject.schedulelab.schedule.outbox.ScheduleOutboxEvent;
import com.etyproject.schedulelab.schedule.outbox.ScheduleOutboxRepository;
import com.etyproject.schedulelab.schedule.repository.ScheduleCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduleCommandService {

    private final ScheduleCommandRepository scheduleRepository;
    private final ScheduleOutboxRepository scheduleOutboxRepository;
    private final ObjectMapper objectMapper;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional
    public UUID create(CreateScheduleRequest request) {
        Schedule schedule = new Schedule(
                request.type(),
                request.title(),
                request.startDate(),
                request.startTime(),
                request.endTime(),
                request.companyName(),
                request.location(),
                request.memo()
        );

        Schedule saved = scheduleRepository.save(schedule);

        ScheduleCreatedEvent event = ScheduleCreatedEvent.from(saved);
        scheduleOutboxRepository.save(new ScheduleOutboxEvent(
                event.eventId(),
                event.scheduleId(),
                "schedule.created",
                objectMapper.writeValueAsString(event)
        ));
        return saved.getId();
    }

    @Transactional
    public void updateCompletion(UUID id, boolean completed) {
        Schedule schedule = scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ScheduleErrorCode.SCHEDULE_NOT_FOUND));

        schedule.changeCompletion(completed);
    }

    @Transactional
    public UpdateInterviewFeedbackResponse updateInterviewFeedback(UUID id, String interviewFeedback) {
        Schedule schedule = scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ScheduleErrorCode.SCHEDULE_NOT_FOUND));

        schedule.updateInterviewFeedback(interviewFeedback);
        return new UpdateInterviewFeedbackResponse(
                schedule.getId(),
                schedule.getTitle(),
                schedule.getInterviewFeedback()
        );
    }

    @Transactional
    public void deleteSchedule(UUID id) {
        Schedule schedule = scheduleRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ScheduleErrorCode.SCHEDULE_NOT_FOUND));

        ScheduleDeletedEvent event = ScheduleDeletedEvent.from(schedule);

        scheduleOutboxRepository.save(new ScheduleOutboxEvent(
                event.eventId(),
                event.scheduleId(),
                "schedule.deleted",
                objectMapper.writeValueAsString(event)
        ));
        schedule.markDeleted(Instant.now());
    }
}
