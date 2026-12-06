package com.etyproject.schedulelab.schedule.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class ScheduleOutBoxPublisher {
    private final ScheduleOutboxRepository scheduleOutboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelay = 3, timeUnit = TimeUnit.SECONDS)
    public void publishPendingEvents() { // 카프카 발행을 주기적으로 실행
        for (ScheduleOutboxEvent event :
        scheduleOutboxRepository.
                findTop20ByPublishedAtIsNullOrderByCreatedAtAscEventIdAsc()) {
            try {
                JsonNode payload = objectMapper.readTree(event.getPayload());

                kafkaTemplate.send(
                        event.getTopic(),
                        event.getScheduleId().toString(),
                        payload
                ).get(5, TimeUnit.SECONDS);

                scheduleOutboxRepository.markPublished(event.getEventId(), Instant.now());
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | TimeoutException | RuntimeException exception) {
                log.warn("Outbox 이벤트 발행 처리 실패. eventId={}", event.getEventId(), exception);
                return;
            }
        }
    }
}
