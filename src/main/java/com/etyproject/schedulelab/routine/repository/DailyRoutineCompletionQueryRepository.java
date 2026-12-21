package com.etyproject.schedulelab.routine.repository;

import com.etyproject.schedulelab.routine.domain.DailyRoutineCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface DailyRoutineCompletionQueryRepository extends JpaRepository<DailyRoutineCompletion, UUID> {
    @Query("""
        select c.dailyRoutine.id
        from DailyRoutineCompletion c
        where c.completedDate = :date
            and c.dailyRoutine.id in (:routineIds)
    """)
    List<UUID> findCompletedRoutineIds(
            @Param("date") LocalDate date,
            @Param("routineIds") List<UUID> routineIds
    );
}
