package com.blackfriday.global.web;

import com.blackfriday.global.web.ApiResponse.InvalidField;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** 모든 예외를 ApiResponse 실패 응답으로 바꾼다 (ADR-015). Security 필터의 401/403도 SecurityConfig가 여기로 넘긴다. */
@Slf4j
@RestControllerAdvice
class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(BusinessException.class)
	ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException e) {
		return toResponse(e.errorCode());
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException e) {
		return toResponse(CommonErrorCode.UNAUTHORIZED);
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException e) {
		return toResponse(CommonErrorCode.FORBIDDEN);
	}

	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception e) {
		log.error("처리하지 못한 예외", e);
		return toResponse(CommonErrorCode.INTERNAL_ERROR); // 예외 메시지는 내부 사정이 담길 수 있어 내보내지 않는다
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<InvalidField> fields = e.getBindingResult().getFieldErrors().stream()
				.map(error -> new InvalidField(error.getField(), error.getDefaultMessage()))
				.toList();
		return ResponseEntity.status(status).headers(headers)
				.body(ApiResponse.fail(CommonErrorCode.INVALID_INPUT, fields));
	}

	/** 잘못된 JSON, 지원하지 않는 메서드, 없는 경로처럼 Spring MVC가 상태를 정한 예외. */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception e, Object body, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		return ResponseEntity.status(status).headers(headers).body(ApiResponse.fail(CommonErrorCode.from(status)));
	}

	private static ResponseEntity<ApiResponse<Void>> toResponse(ErrorCode errorCode) {
		return ResponseEntity.status(errorCode.status()).body(ApiResponse.fail(errorCode));
	}
}
