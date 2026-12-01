package com.etyproject.schedulelab.schedule.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ScheduleCreatedKafkaPublisher {

    private final KafkaTemplate<String, ScheduleCreatedEvent> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishToKafka(ScheduleCreatedEvent event) {
        kafkaTemplate.send(
                "schedule.created",
                event.scheduleId().toString(),
                event
        );
    }
}
