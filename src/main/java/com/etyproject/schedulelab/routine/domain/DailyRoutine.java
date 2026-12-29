package com.etyproject.schedulelab.routine.domain;

import com.etyproject.schedulelab.common.error.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static com.etyproject.schedulelab.routine.exception.DailyRoutineErrorCode.ROUTINE_INVALID_DATE_RANGE;

@Entity
@Table(name = "daily_routines")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyRoutine {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private boolean enabled = true;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public DailyRoutine(
            String title,
            LocalDate startDate,
            LocalDate endDate
    ) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new BusinessException(ROUTINE_INVALID_DATE_RANGE);
        }

        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void changeEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void markDeleted(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
}
