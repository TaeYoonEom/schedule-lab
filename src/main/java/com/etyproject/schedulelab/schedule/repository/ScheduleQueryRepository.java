package com.etyproject.schedulelab.schedule.repository;

import com.etyproject.schedulelab.schedule.domain.Schedule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ScheduleQueryRepository extends JpaRepository<Schedule, UUID> {
    Page<Schedule> findAllByDeletedAtIsNullOrderByStartDateAsc(Pageable pageable);
    Optional<Schedule> findByIdAndDeletedAtIsNull(UUID id);
}
