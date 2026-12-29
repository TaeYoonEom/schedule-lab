package com.etyproject.schedulelab.routine.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineRequest;
import com.etyproject.schedulelab.routine.exception.DailyRoutineErrorCode;
import com.etyproject.schedulelab.routine.repository.DailyRoutineCommandRepository;
import com.etyproject.schedulelab.routine.repository.DailyRoutineCompletionCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyRoutineCommandService {
    private final DailyRoutineCommandRepository dailyRoutineCommandRepository;
    private final DailyRoutineCompletionCommandRepository dailyRoutineCompletionCommandRepository;
    @Transactional
    public UUID create(CreateDailyRoutineRequest request) {
        DailyRoutine dailyRoutine = new DailyRoutine(
                request.title(),
                request.startDate(),
                request.endDate()
        );

        DailyRoutine saved = dailyRoutineCommandRepository.save(dailyRoutine);

        return saved.getId();
    }

    @Transactional
    public void updateCompletion(UUID id, boolean completed) {
        DailyRoutine dailyRoutine =
                dailyRoutineCommandRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new BusinessException(
                                DailyRoutineErrorCode.ROUTINE_NOT_FOUND
                            )
                        );
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        if (completed) {
            dailyRoutineCompletionCommandRepository.
                    insertIfAbsent(
                            UUID.randomUUID(),
                            dailyRoutine.getId(),
                            today
                    );
        } else {
            dailyRoutineCompletionCommandRepository.
                    deleteByRoutineIdAndCompletedDate(
                            id,
                            today
                    );
        }
    }

    @Transactional
    public void updateEnabled(UUID id, boolean enabled) {
        DailyRoutine dailyRoutine =
                dailyRoutineCommandRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new BusinessException(
                                DailyRoutineErrorCode.ROUTINE_NOT_FOUND
                            )
                        );
        dailyRoutine.changeEnabled(enabled);
    }

    @Transactional
    public int disableExpiredRoutines() {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));

        return dailyRoutineCommandRepository.disableExpired(today);
    }

    @Transactional
    public void delete(UUID id) {
        DailyRoutine dailyRoutine =
                dailyRoutineCommandRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new BusinessException(
                                DailyRoutineErrorCode.ROUTINE_NOT_FOUND
                            )
                        );
        dailyRoutine.markDeleted(Instant.now());
    }
}
