package com.etyproject.schedulelab.schedule.service;

import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.schedule.domain.Schedule;
import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;
import com.etyproject.schedulelab.schedule.dto.query.InterviewFeedbackResponse;
import com.etyproject.schedulelab.schedule.dto.query.ScheduleQueryResponse;
import com.etyproject.schedulelab.schedule.exception.ScheduleErrorCode;
import com.etyproject.schedulelab.schedule.repository.ScheduleQueryRepository;
import com.etyproject.schedulelab.schedule.repository.ScheduleSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScheduleQueryService {
    private final ScheduleQueryRepository scheduleQueryRepository;
    private final ScheduleSearchRepository scheduleSearchRepository;

    @Transactional(readOnly = true)
    public Page<ScheduleQueryResponse> findAll(
            ScheduleType type,
            LocalDate from,
            LocalDate to,
            String companyName,
            Pageable pageable
    ) {
        if(from != null && to != null && from.isAfter(to)){
            throw new BusinessException(
                    ScheduleErrorCode.SCHEDULE_INVALID_DATE_RANGE
            );
        }

        Page<Schedule> schedules =
                scheduleSearchRepository.search(type, from, to, companyName, pageable);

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

    @Transactional(readOnly = true)
    public InterviewFeedbackResponse findInterviewFeedback(UUID id){
        Schedule schedule =
                scheduleQueryRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(()->
                                new BusinessException(ScheduleErrorCode.SCHEDULE_NOT_FOUND)
                        );
        if(schedule.getType() != ScheduleType.INTERVIEW){
            throw new BusinessException(
                    ScheduleErrorCode.SCHEDULE_INTERVIEW_FEEDBACK_NOT_ALLOWED
            );
        }
        return InterviewFeedbackResponse.from(schedule);
    }
}
