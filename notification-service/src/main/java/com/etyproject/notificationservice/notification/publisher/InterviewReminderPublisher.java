package com.etyproject.notificationservice.notification.publisher;

import com.etyproject.notificationservice.notification.config.InterviewReminderRabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class InterviewReminderPublisher {

    private final RabbitTemplate rabbitTemplate;

    public boolean publish(UUID scheduleId)
            throws InterruptedException, ExecutionException, TimeoutException {

        // 1. 이번 메시지 한 건의 발행 결과를 확인할 객체를 만든다.
        CorrelationData correlationData = new CorrelationData();

        // 2. 일정 ID를 interview.reminder 큐로 보낸다.
        rabbitTemplate.convertAndSend(
                "",
                InterviewReminderRabbitConfig.INTERVIEW_REMINDER_QUEUE,
                scheduleId.toString(),
                correlationData
        );

        // 3. 방금 보낸 메시지에 대한 RabbitMQ 응답을 최대 5초 기다린다.
        CorrelationData.Confirm confirm =
                correlationData.getFuture().get(5, TimeUnit.SECONDS);

        // 4. RabbitMQ가 확인했고, 메시지가 반환되지 않았으면 성공이다.
        return confirm.ack() && correlationData.getReturned() == null;
    }
}
