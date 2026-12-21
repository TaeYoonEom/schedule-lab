package com.etyproject.schedulelab.routine.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineRequest;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineResponse;
import com.etyproject.schedulelab.routine.service.DailyRoutineCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/routines")
public class DailyRoutineCommandController {
    private final DailyRoutineCommandService dailyRoutineCommandService;

    @PostMapping
    public ResponseEntity<CreateDailyRoutineResponse> create(
            @Valid @RequestBody CreateDailyRoutineRequest request
    ) {
        UUID id = dailyRoutineCommandService.create(request);

        return ApiResponse.success(
                HttpStatus.CREATED,
                new CreateDailyRoutineResponse(id)
        );
    }
}
