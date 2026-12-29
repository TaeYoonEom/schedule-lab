package com.etyproject.schedulelab.routine.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineRequest;
import com.etyproject.schedulelab.routine.dto.command.CreateDailyRoutineResponse;
import com.etyproject.schedulelab.routine.dto.command.UpdateDailyRoutineCompletionRequest;
import com.etyproject.schedulelab.routine.dto.command.UpdateDailyRoutineEnabledRequest;
import com.etyproject.schedulelab.routine.service.DailyRoutineCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PatchMapping("/{id}/completion")
    public ResponseEntity<Void> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDailyRoutineCompletionRequest request
    ) {
        dailyRoutineCommandService.updateCompletion(
                id,
                request.completed()
        );

        return ApiResponse.success(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{id}/enabled")
    public ResponseEntity<Void> updateEnabled(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDailyRoutineEnabledRequest request
    ) {
        dailyRoutineCommandService.updateEnabled(
                id,
                request.enabled()
        );

        return ApiResponse.success(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id
    ) {
        dailyRoutineCommandService.delete(id);

        return ApiResponse.success(HttpStatus.NO_CONTENT);
    }
}
