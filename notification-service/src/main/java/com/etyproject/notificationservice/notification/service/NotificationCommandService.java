package com.etyproject.notificationservice.notification.service;

import com.etyproject.notificationservice.notification.domain.InterviewReminder;
import com.etyproject.notificationservice.notification.domain.Notification;
import com.etyproject.notificationservice.notification.event.ScheduleCreatedEvent;
import com.etyproject.notificationservice.notification.event.ScheduleDeletedEvent;
import com.etyproject.notificationservice.notification.repository.DeletedScheduleRepository;
import com.etyproject.notificationservice.notification.repository.InterviewReminderRepository;
import com.etyproject.notificationservice.notification.repository.NotificationCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationCommandService {
    private final NotificationCommandRepository notificationCommandRepository;
    private final DeletedScheduleRepository deletedScheduleRepository;
    private final InterviewReminderRepository interviewReminderRepository;

    public void handleScheduleCreated(ScheduleCreatedEvent event) {
        if (!"INTERVIEW".equals(event.type())){
            return;
        }

        if(deletedScheduleRepository.existsById(event.scheduleId())){
            return;
        }

        Notification notification = Notification.interviewRegistered(
                event.eventId(),
                event.scheduleId()
        );

        try {
            notificationCommandRepository.saveAndFlush(notification);
        } catch (DataIntegrityViolationException exception) {
            if(!notificationCommandRepository.existsByEventId(event.eventId())){
                // 이미 생성된 이벤트가 존재하는지 확인
                throw exception;
            }
        }
        if(event.startDate() == null) {
            return;
        }

        Instant reminderAt = event.startDate()
                .minusDays(1)
                .atTime(9, 0)
                .atZone(ZoneId.of("Asia/Seoul"))
                .toInstant();

        interviewReminderRepository.insertIfAbsent(event.scheduleId(), reminderAt);
    }

    @Transactional
    public void handleInterviewReminder(UUID scheduleId) {
        if (deletedScheduleRepository.existsById(scheduleId)) {
            return;
        }

        InterviewReminder reminder =
                interviewReminderRepository.findById(scheduleId)
                        .orElse(null);
        if (reminder == null || reminder.getReminderAt().isAfter(Instant.now())) {
            return;
        }

        UUID eventId = UUID.nameUUIDFromBytes(
                ("interview.reminder:" + scheduleId).getBytes(StandardCharsets.UTF_8)
        );

        if (notificationCommandRepository.existsByEventId(eventId)) {
           return;
        }
        Notification notification =
                Notification.interviewReminder(eventId, scheduleId);

        UUID id = UUID.randomUUID();

        notificationCommandRepository.insertIfAbsent(
                id,
                notification.getEventId(),
                notification.getScheduleId(),
                notification.getMessage(),
                notification.getCreatedAt()
        );
    }

    @Transactional
    public void handleScheduleDeleted(ScheduleDeletedEvent event) {
        UUID scheduleId = event.scheduleId();
        Instant deletedAt = Instant.now();

        deletedScheduleRepository.insertIfAbsent(scheduleId, deletedAt);

        notificationCommandRepository.markDeletedByScheduleId(scheduleId, deletedAt);
    }
}
