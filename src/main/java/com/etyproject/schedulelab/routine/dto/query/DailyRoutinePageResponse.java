package com.etyproject.schedulelab.routine.dto.query;

import org.springframework.data.domain.Page;

import java.util.List;

public record DailyRoutinePageResponse(
    List<DailyRoutineQueryResponse> content,
    int page,
    int size,
    long totalElements,
    int totalPages
) {
    public static DailyRoutinePageResponse from(
            Page<DailyRoutineQueryResponse> result
    ) {
        return new DailyRoutinePageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
