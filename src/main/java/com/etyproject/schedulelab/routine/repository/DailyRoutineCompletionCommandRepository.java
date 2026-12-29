package com.etyproject.schedulelab.routine.repository;

import com.etyproject.schedulelab.routine.domain.DailyRoutineCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

public interface DailyRoutineCompletionCommandRepository extends JpaRepository<DailyRoutineCompletion, UUID> {

    @Transactional
    @Modifying
    @Query("""
        DELETE FROM DailyRoutineCompletion c
        WHERE c.dailyRoutine.id = :id
            AND c.completedDate = :date
    """)
    int deleteByRoutineIdAndCompletedDate(
            @Param("id") UUID dailyRoutineId,
            @Param("date") LocalDate date
    );

    @Transactional
    @Modifying
    @Query(value = """
        INSERT INTO daily_routine_completions(id, routine_id, completed_date)
        VALUES (:id, :routineId, :completedDate)
        ON CONFLICT (routine_id, completed_date) DO NOTHING
    """, nativeQuery = true)
    int insertIfAbsent(
            @Param("id") UUID dailyRoutineCompletionId,
            @Param("routineId") UUID dailyRoutineId,
            @Param("completedDate") LocalDate completedDate
    );
}
