package com.etyproject.notificationservice.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaDltTopicConfig {

    @Bean
    public NewTopic scheduleCreatedDlt() {
        return TopicBuilder.name("schedule.created-dlt")
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic scheduleDeletedDlt() {
        return TopicBuilder.name("schedule.deleted-dlt")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
