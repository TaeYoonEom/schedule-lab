package com.etyproject.schedulelab.routine.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.routine.domain.DailyRoutine;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutineQueryResponse;
import com.etyproject.schedulelab.routine.exception.DailyRoutineErrorCode;
import com.etyproject.schedulelab.routine.repository.DailyRoutineQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyRoutineQueryService {
    private final DailyRoutineQueryRepository dailyRoutineQueryRepository;

    @Transactional(readOnly = true)
    public Page<DailyRoutineQueryResponse> findToday(Pageable pageable) {
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Seoul"));
        Page<DailyRoutine> routines =
                dailyRoutineQueryRepository.findActiveOn(
                        today,
                        pageable
                );
        return routines.map(DailyRoutineQueryResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<DailyRoutineQueryResponse> findAll(Pageable pageable) {
        Page<DailyRoutine> routines =
                dailyRoutineQueryRepository.findAll(pageable);

        return routines.map(DailyRoutineQueryResponse::from);
    }

    @Transactional(readOnly = true)
    public DailyRoutineQueryResponse findById(UUID id) {
        DailyRoutine dailyRoutine =
                dailyRoutineQueryRepository.findById(id)
                        .orElseThrow(() -> new BusinessException(
                                DailyRoutineErrorCode.ROUTINE_NOT_FOUND
                            )
                        );

        return DailyRoutineQueryResponse.from(dailyRoutine);
    }
}
