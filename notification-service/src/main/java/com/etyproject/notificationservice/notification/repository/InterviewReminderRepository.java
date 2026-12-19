package com.etyproject.notificationservice.notification.repository;

import com.etyproject.notificationservice.notification.domain.InterviewReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface InterviewReminderRepository extends JpaRepository<InterviewReminder, UUID> {

    @Transactional
    @Modifying
    @Query(value = """
        INSERT INTO interview_reminders (schedule_id, reminder_at)
        VALUES (:scheduleId, :reminderAt)
        ON CONFLICT (schedule_id) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(
            @Param("scheduleId") UUID scheduleId,
            @Param("reminderAt") Instant reminderAt
    );

    @Query("""
        select r
        from InterviewReminder r
        where r.reminderAt <= :now
          and r.publishedAt is null
          and not exists (
              select d.scheduleId
              from DeletedSchedule d
              where d.scheduleId = r.scheduleId
          )
        order by r.reminderAt asc
        """)
    List<InterviewReminder> findDueReminders(@Param("now") Instant now);

    @Transactional
    @Modifying
    @Query(value = """
        UPDATE interview_reminders
        SET published_at = :publishedAt
        WHERE schedule_id = :scheduleId
            AND published_at IS NULL
        """, nativeQuery = true)
    int markPublished(
            @Param("scheduleId") UUID scheduleId,
            @Param("publishedAt") Instant publishedAt
    );

}
