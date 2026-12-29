package com.etyproject.schedulelab.routine.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutineQueryResponse;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutineTodayResponse;
import com.etyproject.schedulelab.routine.exception.DailyRoutineErrorCode;
import com.etyproject.schedulelab.routine.repository.DailyRoutineCompletionQueryRepository;
import com.etyproject.schedulelab.routine.repository.DailyRoutineQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyRoutineQueryService {
    private final DailyRoutineQueryRepository dailyRoutineQueryRepository;
    private final DailyRoutineCompletionQueryRepository dailyRoutineCompletionQueryRepository;

    @Transactional(readOnly = true)
    public Page<DailyRoutineTodayResponse> findToday(Pageable pageable) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        Page<DailyRoutine> routines =
                dailyRoutineQueryRepository.findActiveOn(
                        today,
                        pageable
                );
        List<UUID> routineIds = routines.getContent().stream()
                .map(DailyRoutine::getId)
                .toList();

        Set<UUID> completedIds = routineIds.isEmpty()
                ? Set.of()
                : new HashSet<>(dailyRoutineCompletionQueryRepository
                .findCompletedRoutineIds(today, routineIds));

        return routines.map(routine -> DailyRoutineTodayResponse.from(
                routine,
                completedIds.contains(routine.getId())
        ));
    }

    @Transactional(readOnly = true)
    public Page<DailyRoutineQueryResponse> findAll(Pageable pageable) {
        Page<DailyRoutine> routines =
                dailyRoutineQueryRepository.findAllByDeletedAtIsNull(pageable);

        return routines.map(DailyRoutineQueryResponse::from);
    }

    @Transactional(readOnly = true)
    public DailyRoutineQueryResponse findById(UUID id) {
        DailyRoutine dailyRoutine =
                dailyRoutineQueryRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new BusinessException(
                                DailyRoutineErrorCode.ROUTINE_NOT_FOUND
                            )
                        );

        return DailyRoutineQueryResponse.from(dailyRoutine);
    }
}
