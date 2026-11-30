package com.etyproject.schedulelab.schedule.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.dto.query.ScheduleQueryResponse;
import com.etyproject.schedulelab.schedule.exception.ScheduleErrorCode;
import com.etyproject.schedulelab.schedule.repository.ScheduleQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduleQueryService {
    private final ScheduleQueryRepository scheduleQueryRepository;

    @Transactional(readOnly = true)
    public Page<ScheduleQueryResponse> findAll(Pageable pageable) {
        Page<Schedule> schedules =
                scheduleQueryRepository.findAllByDeletedAtIsNullOrderByStartDateAsc(pageable);

        return schedules.map(ScheduleQueryResponse::from);
    }

    @Transactional(readOnly = true)
    public ScheduleQueryResponse findById(UUID id){
        Schedule schedule =
                scheduleQueryRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(()->
                                new BusinessException(ScheduleErrorCode.SCHEDULE_NOT_FOUND)
                        );
        return ScheduleQueryResponse.from(schedule);
    }
}
