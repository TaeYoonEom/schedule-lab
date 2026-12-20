package com.etyproject.schedulelab.routine.exception;

import com.etyproject.schedulelab.common.error.ErrorCode;
import com.etyproject.schedulelab.common.error.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum DailyRoutineErrorCode implements ErrorCode {

    ROUTINE_INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION,"종료 시각을 입력하려면 시작 시각이 있어야 하고, 종료 시각은 시작 시각보다 늦어야 합니다."),

    ;

    private final HttpStatus status;
    private final ErrorType type;
    private final String message;
}
