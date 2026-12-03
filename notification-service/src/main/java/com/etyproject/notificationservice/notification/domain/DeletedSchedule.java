package com.etyproject.notificationservice.notification.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deleted_schedules")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeletedSchedule {
    @Id
    @Column(name = "schedule_id")
    private UUID scheduleId;

    @Column(name = "deleted_at", nullable = false)
    private Instant deletedAt;
}
