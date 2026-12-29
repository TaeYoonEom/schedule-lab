package com.etyproject.schedulelab.routine.repository;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DailyRoutineQueryRepository extends JpaRepository<DailyRoutine, UUID> {
    @Query("""
        select r from DailyRoutine r
        where r.enabled = true
            and (r.startDate is null or r.startDate <= :date)
            and (r.endDate is null or r.endDate >= :date)
            and (r.deletedAt is null)
        order by r.title asc, r.id asc
    """)
    Page<DailyRoutine> findActiveOn(@Param("date") LocalDate date, Pageable pageable);

    Page<DailyRoutine> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<DailyRoutine> findByIdAndDeletedAtIsNull(UUID id);
}
