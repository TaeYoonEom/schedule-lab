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
    ROUTINE_TITLE_REQUIRED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "루틴 제목은 필수입니다."),
    INVALID_ROUTINE_REQUEST(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "루틴 등록 요청을 확인해주세요."),
    ROUTINE_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorType.NOT_FOUND, "해당 루틴이 존재하지 않습니다."),


    ;

    private final HttpStatus status;
    private final ErrorType type;
    private final String message;
}
