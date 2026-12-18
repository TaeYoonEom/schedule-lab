package com.etyproject.notificationservice.notification.publisher;

import com.etyproject.notificationservice.notification.config.InterviewReminderRabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InterviewReminderPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(UUID scheduleId) {
        rabbitTemplate.convertAndSend(
                "",
                InterviewReminderRabbitConfig.INTERVIEW_REMINDER_QUEUE,
                scheduleId.toString()
        );
    }
}
