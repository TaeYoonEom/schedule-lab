package com.etyproject.schedulelab.schedule.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Table(name = "schedule_outbox_events")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScheduleOutboxEvent {

    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "schedule_id", nullable = false)
    private UUID scheduleId;

    @Column(nullable = false)
    private String topic;

    @Column(nullable = false, columnDefinition = "text")
    private String payload; // 이벤트 내용 JSON으로 저장

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at") // null: 발행 대기, 시각 존재: 발행 완료
    private Instant publishedAt;

    public ScheduleOutboxEvent(
            UUID eventId,
            UUID scheduleId,
            String topic,
            String payload
    ) {
        this.eventId = eventId;
        this.scheduleId = scheduleId;
        this.topic = topic;
        this.payload = payload;
        this.createdAt = Instant.now();
    }
}
