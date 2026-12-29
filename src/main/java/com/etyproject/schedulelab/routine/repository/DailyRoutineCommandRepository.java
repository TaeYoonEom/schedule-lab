package com.etyproject.schedulelab.routine.repository;

import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface DailyRoutineCommandRepository extends JpaRepository<DailyRoutine, UUID> {

    @Modifying(clearAutomatically = true)
    @Query("""
        update DailyRoutine r
        set r.enabled = false
        where r.enabled = true and r.endDate < :today
    """)
    int disableExpired(
            @Param("today")LocalDate today
    );

    Optional<DailyRoutine> findByIdAndDeletedAtIsNull(UUID id);
}
