package com.etyproject.notificationservice.notification.service;

import com.etyproject.notificationservice.notification.domain.Notification;
import com.etyproject.notificationservice.notification.event.ScheduleCreatedEvent;
import com.etyproject.notificationservice.notification.repository.NotificationCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationCommandService {
    private final NotificationCommandRepository notificationCommandRepository;

    public void handleScheduleCreated(ScheduleCreatedEvent event) {
        if (!"INTERVIEW".equals(event.type())){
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
    }
}
