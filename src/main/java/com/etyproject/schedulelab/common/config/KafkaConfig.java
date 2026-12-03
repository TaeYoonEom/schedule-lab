package com.etyproject.schedulelab.common.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic scheduleCreatedTopic() {
        return TopicBuilder.name("schedule.created")
                .partitions(1) // 토픽 안에 메시지가 쌓이는 공간 1개 생성
                .replicas(1) // 	파티션 데이터를 브로커에 저장
                .build();
    }

    @Bean
    public NewTopic scheduleDeletedTopic() {
        return TopicBuilder.name("schedule.deleted")
                .partitions(1)
                .replicas(1)
                .build();
    }
}
