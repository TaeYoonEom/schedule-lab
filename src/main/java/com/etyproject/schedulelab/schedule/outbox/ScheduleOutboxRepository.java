package com.etyproject.schedulelab.schedule.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScheduleOutboxRepository extends JpaRepository<ScheduleOutboxEvent, UUID> {
    List<ScheduleOutboxEvent> findTop20ByPublishedAtIsNullOrderByCreatedAtAscEventIdAsc();

    @Modifying
    @Transactional
    @Query("""
        update ScheduleOutboxEvent e
        set e.publishedAt = :publishedAt
        where e.eventId = :eventId
            and e.publishedAt is null
        """)
    void markPublished(
            @Param("eventId") UUID eventId,
            @Param("publishedAt") Instant publishedAt
    );
}
