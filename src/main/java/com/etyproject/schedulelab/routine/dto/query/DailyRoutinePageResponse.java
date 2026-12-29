package com.etyproject.schedulelab.routine.dto.query;

import org.springframework.data.domain.Page;

import java.util.List;

public record DailyRoutinePageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static <T> DailyRoutinePageResponse<T> from(Page<T> result) {
        return new DailyRoutinePageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
