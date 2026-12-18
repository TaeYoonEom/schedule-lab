package com.etyproject.notificationservice.notification.domain;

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
@Table(name = "interview_reminders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class InterviewReminder {

    @Id
    @Column(name = "schedule_id")
    private UUID scheduleId;

    @Column(name = "reminder_at", nullable = false)
    private Instant reminderAt; // 리마인더 예약 시각

    @Column(name = "published_at")
    private Instant publishedAt; // 작업 메시지 수신 시각
}
