package com.etyproject.notificationservice.notification.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InterviewReminderRabbitConfig {

    public static final String INTERVIEW_REMINDER_QUEUE = "interview.reminder";

    @Bean
    public Queue interviewReminderQueue() {
        return QueueBuilder.durable(INTERVIEW_REMINDER_QUEUE).build();
    }
}
