package com.etyproject.schedulelab.schedule.service;

import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.dto.query.ScheduleQueryResponse;
import com.etyproject.schedulelab.schedule.repository.ScheduleQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}
