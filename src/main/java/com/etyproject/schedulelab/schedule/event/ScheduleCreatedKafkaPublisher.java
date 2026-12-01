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
                "schedule.created", // 알람 서비스에서 받을 Kafka 토픽 이름
                event.scheduleId().toString(), // key-serializer로 문자열 직렬화
                event // value-serializer로 3개 컬럼 json 직렬화
        );
    }
}
