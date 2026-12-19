package com.etyproject.notificationservice.notification.event;

import com.etyproject.notificationservice.notification.config.InterviewReminderRabbitConfig;
import com.etyproject.notificationservice.notification.service.NotificationCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InterviewReminderRabbitConsumer {
    private final NotificationCommandService notificationCommandService;

    @RabbitListener(queues = InterviewReminderRabbitConfig.INTERVIEW_REMINDER_QUEUE)
    public void consume(String scheduleId){
        notificationCommandService.handleInterviewReminder(
                UUID.fromString(scheduleId)
        );
    }
}
