package com.etyproject.schedulelab.schedule.dto.query;

import org.springframework.data.domain.Page;

import java.util.List;

public record SchedulePageResponse(
        List<ScheduleQueryResponse> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static SchedulePageResponse from(
            Page<ScheduleQueryResponse> result
    ) {
        return new SchedulePageResponse(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}