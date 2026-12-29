package com.etyproject.schedulelab.schedule.controller;

import com.etyproject.schedulelab.common.response.ApiResponse;
import com.etyproject.schedulelab.schedule.dto.command.*;
import com.etyproject.schedulelab.schedule.service.ScheduleCommandService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleCommandController {
    private final ScheduleCommandService scheduleCommandService;

    @PostMapping
    public ResponseEntity<CreateScheduleResponse> create(
            @Valid @RequestBody CreateScheduleRequest request
    ){
        UUID id = scheduleCommandService.create(request);

        return ApiResponse.success(
                HttpStatus.CREATED,
                new CreateScheduleResponse(id)
        );
    }

    @PatchMapping("/{id}/completion")
    public ResponseEntity<Void> updateCompletion(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateScheduleCompletionRequest request
            ) {
        scheduleCommandService.updateCompletion(id, request.completed());
        return ApiResponse.success(HttpStatus.OK);
    }

    @PatchMapping("/{id}/interview-feedback")
    public ResponseEntity<UpdateInterviewFeedbackResponse> updateInterviewFeedback(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdateInterviewFeedbackRequest request
            ) {
        UpdateInterviewFeedbackResponse response =
                scheduleCommandService.updateInterviewFeedback(id, request.interviewFeedback());

        return ApiResponse.success(HttpStatus.OK, response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchedule(
            @PathVariable("id") UUID id
    ) {
        scheduleCommandService.deleteSchedule(id);
        return ApiResponse.success(HttpStatus.NO_CONTENT);
    }
}
