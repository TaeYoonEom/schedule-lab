package com.etyproject.schedulelab.schedule.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class ScheduleDeletedKafkaPublisher {

    private final KafkaTemplate<String, ScheduleDeletedEvent> kafkaTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void PublishToKafka(ScheduleDeletedEvent event) {
        kafkaTemplate.send(
                "schedule.deleted",
                event.scheduleId().toString(),
                event
        );
    }
}
