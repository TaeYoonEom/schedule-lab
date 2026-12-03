package com.etyproject.schedulelab.schedule.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.dto.command.CreateScheduleRequest;
import com.etyproject.schedulelab.schedule.dto.command.UpdateInterviewFeedbackResponse;
import com.etyproject.schedulelab.schedule.event.ScheduleCreatedEvent;
import com.etyproject.schedulelab.schedule.event.ScheduleDeletedEvent;
import com.etyproject.schedulelab.schedule.exception.ScheduleErrorCode;
import com.etyproject.schedulelab.schedule.repository.ScheduleCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduleCommandService {

    private final ScheduleCommandRepository scheduleRepository;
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
        applicationEventPublisher.publishEvent(ScheduleCreatedEvent.from(saved));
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

        applicationEventPublisher.publishEvent(ScheduleDeletedEvent.from(schedule));
        schedule.markDeleted(Instant.now());
    }
}
