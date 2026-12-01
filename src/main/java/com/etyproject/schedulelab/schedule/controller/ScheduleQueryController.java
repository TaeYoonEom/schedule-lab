package com.etyproject.schedulelab.schedule.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.schedule.domain.enums.ScheduleType;
import com.etyproject.schedulelab.schedule.dto.query.InterviewFeedbackResponse;
import com.etyproject.schedulelab.schedule.dto.query.SchedulePageResponse;
import com.etyproject.schedulelab.schedule.dto.query.ScheduleQueryResponse;
import com.etyproject.schedulelab.schedule.service.ScheduleQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleQueryController {
    private final ScheduleQueryService scheduleQueryService;

    @GetMapping
    public ResponseEntity<SchedulePageResponse> findAll(
            @RequestParam(name = "type", required = false) ScheduleType type,
            @RequestParam(name = "from", required = false) LocalDate from,
            @RequestParam(name = "to",  required = false) LocalDate to,
            @RequestParam(name = "companyName", required = false) String companyName,
            Pageable pageable
    ) {
        Page<ScheduleQueryResponse> result =
                scheduleQueryService.findAll(
                        type,
                        from,
                        to,
                        companyName,
                        pageable
                );
        return ApiResponse.success(
                HttpStatus.OK,
                SchedulePageResponse.from(result)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ScheduleQueryResponse> findById(
            @PathVariable UUID id
    ) {
        ScheduleQueryResponse result =
                scheduleQueryService.findById(id);

        return ApiResponse.success(
                HttpStatus.OK,
                result
        );
    }

    @GetMapping("/{id}/interview-feedback")
    public ResponseEntity<InterviewFeedbackResponse> findInterviewFeedback(
            @PathVariable UUID id
    ) {
        InterviewFeedbackResponse result =
                scheduleQueryService.findInterviewFeedback(id);

        return ApiResponse.success(
                HttpStatus.OK,
                result
        );
    }
}
