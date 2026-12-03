package com.etyproject.notificationservice.notification.repository;

import com.etyproject.notificationservice.notification.domain.DeletedSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface DeletedScheduleRepository extends JpaRepository<DeletedSchedule, UUID> {

    @Modifying
    @Query(value = """
        INSERT INTO deleted_schedules (schedule_id, deleted_at)
        VALUES (:scheduleId, :deletedAt)
        ON CONFLICT (schedule_id) DO NOTHING 
        """, nativeQuery = true)
    int insertIfAbsent(@Param("scheduleId") UUID scheduleId,
                       @Param("deletedAt") Instant deletedAt);
}
