package com.etyproject.schedulelab.routine.exception;

import com.etyproject.schedulelab.common.error.ApiErrorResponse;
import com.etyproject.schedulelab.common.error.BusinessException;
import com.etyproject.schedulelab.common.error.ErrorCode;
import com.etyproject.schedulelab.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.etyproject.schedulelab.routine")
public class DailyRoutineExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(
            MethodArgumentNotValidException exception
    ) {
        FieldError fieldError = exception.getBindingResult().getFieldError();
        String field = fieldError == null ? "" : fieldError.getField();

        ErrorCode errorCode = switch (field) {
            case "title" -> DailyRoutineErrorCode.ROUTINE_TITLE_REQUIRED;
            default -> DailyRoutineErrorCode.INVALID_ROUTINE_REQUEST;
        };

        return ApiResponse.error(errorCode);
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusinessException(
            BusinessException exception
    ) {
        return ApiResponse.error(exception.getErrorCode());
    }
}
