package com.etyproject.notificationservice.notification.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private UUID eventId;

    @Column(nullable = false)
    private UUID scheduleId;

    @Column(nullable = false)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    private Notification(
            UUID eventId,
            UUID scheduleId,
            String message,
            Instant createdAt
    ) {
        this.eventId = eventId;
        this.scheduleId = scheduleId;
        this.message = message;
        this.createdAt = createdAt;
    }

    public static Notification interviewRegistered(
            UUID eventId,
            UUID scheduleId
    ) {
        return new Notification(
                eventId,
                scheduleId,
                "면접 일정이 등록되었습니다.",
                Instant.now()
        );
    }

    public static Notification interviewReminder(
            UUID eventId,
            UUID scheduleId
    ) {
        return new Notification(
                eventId,
                scheduleId,
                "면접 일정을 확인해주세요.",
                Instant.now()
        );
    }
}
