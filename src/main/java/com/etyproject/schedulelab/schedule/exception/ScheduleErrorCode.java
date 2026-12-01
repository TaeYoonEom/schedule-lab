package com.etyproject.schedulelab.schedule.exception;

import com.etyproject.schedulelab.common.error.ErrorCode;
import com.etyproject.schedulelab.common.error.ErrorType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ScheduleErrorCode implements ErrorCode {

    INVALID_SCHEDULE_REQUEST(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "일정 요청값을 확인해 주세요."),
    SCHEDULE_TYPE_REQUIRED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "일정 유형은 필수입니다."),
    SCHEDULE_TITLE_REQUIRED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "제목은 필수입니다."),
    SCHEDULE_START_DATE_REQUIRED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "시작 날짜는 필수입니다."),
    SCHEDULE_COMPANY_REQUIRED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION,"면접과 지원 마감 일정에는 회사명이 필요합니다."),
    SCHEDULE_INVALID_TIME_RANGE(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION,"종료 시각을 입력하려면 시작 시각이 있어야 하고, 종료 시각은 시작 시각보다 늦어야 합니다."),
    SCHEDULE_NOT_FOUND(HttpStatus.NOT_FOUND, ErrorType.NOT_FOUND, "일정을 찾을 수 없습니다."),
    SCHEDULE_INVALID_DATE_RANGE(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "검색 종료 날짜는 시작 날짜와 같거나 이후여야 합니다."),
    SCHEDULE_INTERVIEW_FEEDBACK_NOT_ALLOWED(HttpStatus.BAD_REQUEST, ErrorType.VALIDATION, "면접 일정에만 회고를 작성할 수 있습니다."),


    ;

    private final HttpStatus status;
    private final ErrorType type;
    private final String message;
}
