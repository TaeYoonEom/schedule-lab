package com.etyproject.schedulelab.schedule.outbox;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ScheduleOutboxPublisherTest {

    @Mock
    private ScheduleOutboxRepository scheduleOutboxRepository;

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Test
    @DisplayName("Kafka 전송에 실패하면 Outbox를 발행 완료로 표시하지 않는다")
    void leavesEventPendingWhenKafkaSendFails() {
        // Given
        UUID scheduleId = UUID.randomUUID();
        ScheduleOutboxEvent event = new ScheduleOutboxEvent(
                UUID.randomUUID(),
                scheduleId,
                "schedule.created",
                "{\"type\":\"INTERVIEW\"}"
        );

        when(scheduleOutboxRepository.findTop20ByPublishedAtIsNullOrderByCreatedAtAscEventIdAsc())
                .thenReturn(List.of(event));
        when(kafkaTemplate.send(eq("schedule.created"), eq(scheduleId.toString()), any(JsonNode.class)))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("Kafka 전송 실패")));

        ScheduleOutBoxPublisher publisher =
                new ScheduleOutBoxPublisher(scheduleOutboxRepository, kafkaTemplate, JsonMapper.builder().build());

        // When
        publisher.publishPendingEvents();

        // Then
        verify(kafkaTemplate)
                .send(eq("schedule.created"), eq(scheduleId.toString()), any(JsonNode.class));

        verify(scheduleOutboxRepository, never()).markPublished(any(), any());
    }
}
