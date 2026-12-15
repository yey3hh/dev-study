package com.moodarchive.backend.exception;

import com.moodarchive.backend.dto.common.ApiResponseDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.ErrorResponseException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.Optional;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleIllegalArgumentException(IllegalArgumentException e) {
        // 1. 경고 로그 기록
        log.warn("유효성 검증 실패: {}", e.getMessage());

        // 2. HTTP 400 상태 코드 및 공통 오류 응답 반환
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDto.error("BAD_REQUEST", e.getMessage()));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleEntityNotFoundException(EntityNotFoundException e) {
        log.warn("데이터 조회 실패 : {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponseDto.error("NOT_FOUND", e.getMessage()));
    }

    @ExceptionHandler(ErrorResponseException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleErrorResponseException(ErrorResponseException e) {
        log.warn("HTTP 요청 오류 : {}", e.getMessage());

        return ResponseEntity.status(e.getStatusCode()).body(ApiResponseDto.error("HTTP_ERROR",  "잘못된 요청입니다."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.warn("지원하지 않는 HTTP 메서드 : {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(e.getHeaders()).body(ApiResponseDto.error("METHOD_NOT_ALLOWED",  "지원하지 않는 HTTP 메서드입니다."));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e) {
        String message = Optional.ofNullable(
                        e.getBindingResult().getFieldError()
                )
                .map(FieldError::getDefaultMessage)
                .orElse("요청 데이터가 올바르지 않습니다.");

        log.warn("요청 데이터 유효성 검증 실패: {}", message);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDto.error("VALIDATION_ERROR", message));
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMissingServletRequestPartException(
            MissingServletRequestPartException e) {

        log.warn("필수 요청 데이터 누락: {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponseDto.error("BAD_REQUEST", "필수 요청 데이터가 누락되었습니다."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleMaxUploadSizeExceededException(
            MaxUploadSizeExceededException e) {

        log.warn("업로드 허용 용량 초과: {}", e.getMessage());

        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).body(ApiResponseDto.error("PAYLOAD_TOO_LARGE", "업로드 허용 용량을 초과했습니다."));
    }



    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<Void>> handleException(Exception e) {
        log.error("예상하지 못한 오류 발생 : {}", e.getMessage(), e);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponseDto.error("INTERNAL_ERROR",  "내부 오류가 발생했습니다."));
    }
}
