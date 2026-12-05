package com.etyproject.notificationservice.notification.config;

import io.micrometer.core.instrument.MeterRegistry;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;
import org.springframework.kafka.support.serializer.DeserializationException;

@Configuration
public class KafkaErrorHandlerConfig {

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(MeterRegistry meterRegistry) {
        DefaultErrorHandler handler = new DefaultErrorHandler();

        handler.setRetryListeners(new RetryListener() {
            @Override
            public void failedDelivery(
                    ConsumerRecord<?, ?> recode, Exception exception, int deliveryAttempt
            ) {
                // 각 처리 시도에서는 카운터를 올리지 않는다.
            }

            @Override
            public void recovered(ConsumerRecord<?, ?> record, Exception exception) {
                if (isDeserializationFailure(exception)) {
                    meterRegistry.counter(
                            "notification.kafka.deserialization.failures",
                            "topic", record.topic()
                    ).increment();
                }
            }
        });

        return handler;
    }

    private boolean isDeserializationFailure(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof DeserializationException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
