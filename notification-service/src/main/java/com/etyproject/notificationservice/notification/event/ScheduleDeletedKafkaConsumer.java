package com.etyproject.notificationservice.notification.event;

import com.etyproject.notificationservice.notification.service.NotificationCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ScheduleDeletedKafkaConsumer {

    private final NotificationCommandService notificationCommandService;

    @KafkaListener(
            topics = "schedule.deleted",
            properties = "spring.json.value.default.type="
                    + "com.etyproject.notificationservice.notification.event.ScheduleDeletedEvent"
    )
    public void consume(ScheduleDeletedEvent event) {
        notificationCommandService.handleScheduleDeleted(event);
    }
}
