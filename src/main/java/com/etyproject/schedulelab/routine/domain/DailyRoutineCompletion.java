package com.etyproject.schedulelab.routine.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "daily_routine_completions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"routine_id", "completed_date"}
        )
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyRoutineCompletion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "routine_id", nullable = false)
    private DailyRoutine dailyRoutine;

    @Column(name = "completed_date", nullable = false)
    private LocalDate completedDate;

    public DailyRoutineCompletion(
            DailyRoutine dailyRoutine,
            LocalDate completedDate
    ) {
        this.dailyRoutine = dailyRoutine;
        this.completedDate = completedDate;
    }
}
