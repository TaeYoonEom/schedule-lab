package com.etyproject.notificationservice.notification.event;

import com.etyproject.notificationservice.notification.service.NotificationCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduleCreatedKafkaConsumer {

    private final NotificationCommandService notificationCommandService;

    @KafkaListener(topics = "schedule.created")
    public void consume(ScheduleCreatedEvent event) {
        notificationCommandService.handleScheduleCreated(event);
    }
}
