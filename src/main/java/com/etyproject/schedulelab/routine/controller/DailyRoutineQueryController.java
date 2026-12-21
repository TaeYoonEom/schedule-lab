package com.etyproject.schedulelab.routine.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutinePageResponse;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutineQueryResponse;
import com.etyproject.schedulelab.routine.dto.query.DailyRoutineTodayResponse;
import com.etyproject.schedulelab.routine.service.DailyRoutineQueryService;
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
@RequiredArgsConstructor
@RequestMapping("/routines")
public class DailyRoutineQueryController {
    private final DailyRoutineQueryService dailyRoutineQueryService;

    @GetMapping("/today")
    public ResponseEntity<DailyRoutinePageResponse<DailyRoutineTodayResponse>> findToday(
            Pageable pageable
    ) {
        Page<DailyRoutineTodayResponse> result =
                dailyRoutineQueryService.findToday(pageable);

        return ApiResponse.success(HttpStatus.OK, DailyRoutinePageResponse.from(result));
    }

    @GetMapping
    public ResponseEntity<DailyRoutinePageResponse<DailyRoutineQueryResponse>> findAll(
            Pageable pageable
    ) {
        Page<DailyRoutineQueryResponse> result =
                dailyRoutineQueryService.findAll(pageable);

        return ApiResponse.success(HttpStatus.OK, DailyRoutinePageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DailyRoutineQueryResponse> findById(
            @PathVariable UUID id
    ) {
        DailyRoutineQueryResponse result =
                dailyRoutineQueryService.findById(id);
        return ApiResponse.success(
                HttpStatus.OK,
                result
        );
    }
}
