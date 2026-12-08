package com.etyproject.notificationservice.notification;

import com.etyproject.notificationservice.notification.event.ScheduleDeletedEvent;
import com.etyproject.notificationservice.notification.service.NotificationCommandService;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest(properties = "spring.kafka.consumer.auto-offset-reset=earliest")
@EmbeddedKafka(
        partitions = 1,
        topics = {"schedule.created", "schedule.deleted", "schedule.deleted-dlt"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class NotificationKafkaRetryTest {

    @Autowired
    private KafkaTemplate<String, Object> dltKafkaTemplate;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @MockitoBean
    private NotificationCommandService notificationCommandService;

    @Test
    @DisplayName("일시적인 저장 오류가 발생하면 같은 Kafka 이벤트를 재시도한다")
    void retriesAfterTemporaryStorageFailure() throws Exception {
        // Given
        ScheduleDeletedEvent event =
                new ScheduleDeletedEvent(UUID.randomUUID(), UUID.randomUUID());

        doThrow(new TransientDataAccessResourceException("일시적인 DB 오류"))
                .doNothing()
                .when(notificationCommandService)
                .handleScheduleDeleted(event);

        // When
        dltKafkaTemplate
                .send("schedule.deleted", event.scheduleId().toString(), event)
                .get(10, TimeUnit.SECONDS);

        // Then
        verify(notificationCommandService, timeout(15_000).times(2))
                .handleScheduleDeleted(event);
    }

    @Test
    @DisplayName("저장에 세 번 실패하면 원본 이벤트를 DLT에 보낸다")
    void sendsEventToDltAfterRetryLimit() throws Exception {
        // Given
        ScheduleDeletedEvent event =
                new ScheduleDeletedEvent(UUID.randomUUID(), UUID.randomUUID());

        doThrow(new TransientDataAccessResourceException("테스트 저장 오류"))
                .when(notificationCommandService)
                .handleScheduleDeleted(event);

        try (Consumer<String, String> dltConsumer = new DefaultKafkaConsumerFactory<>(
                KafkaTestUtils.consumerProps(embeddedKafkaBroker, "notification-dlt-test", false),
                new StringDeserializer(),
                new StringDeserializer()
        ).createConsumer()) {
            embeddedKafkaBroker.consumeFromAnEmbeddedTopic(
                    dltConsumer, true, "schedule.deleted-dlt"
            );

            // When
            dltKafkaTemplate.send("schedule.deleted", event.scheduleId().toString(), event)
                    .get(10, TimeUnit.SECONDS);

            // Then
            ConsumerRecord<String, String> failedRecord = KafkaTestUtils.getSingleRecord(
                    dltConsumer, "schedule.deleted-dlt", Duration.ofSeconds(15)
            );

            verify(notificationCommandService, times(3)).handleScheduleDeleted(event);
            assertThat(failedRecord.value()).contains(event.eventId().toString());

            assertThat(new String(
                    failedRecord.headers().lastHeader(KafkaHeaders.DLT_ORIGINAL_TOPIC).value(),
                    StandardCharsets.UTF_8
            )).isEqualTo("schedule.deleted");

            assertThat(new String(
                    failedRecord.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_STACKTRACE).value(),
                    StandardCharsets.UTF_8
            )).contains("테스트 저장 오류");
        }
    }
}