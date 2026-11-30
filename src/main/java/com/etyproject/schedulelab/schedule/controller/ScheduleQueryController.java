package com.etyproject.schedulelab.schedule.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.schedule.dto.query.SchedulePageResponse;
import com.etyproject.schedulelab.schedule.dto.query.ScheduleQueryResponse;
import com.etyproject.schedulelab.schedule.service.ScheduleQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleQueryController {
    private final ScheduleQueryService scheduleQueryService;

    @GetMapping
    public ResponseEntity<SchedulePageResponse> findAll(
            Pageable pageable
    ) {
        Page<ScheduleQueryResponse> result =
                scheduleQueryService.findAll(pageable);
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
}
