package com.blackfriday.global.web;

import java.util.List;

/** 모든 API 응답의 껍데기 (ADR-015). 성공 여부는 HTTP 상태 코드와 함께 맞춰 보낸다. */
public record ApiResponse<T>(boolean success, T data, ErrorBody error) {

	public static <T> ApiResponse<T> ok(T data) {
		return new ApiResponse<>(true, data, null);
	}

	public static ApiResponse<Void> fail(ErrorCode errorCode) {
		return fail(errorCode, null);
	}

	public static ApiResponse<Void> fail(ErrorCode errorCode, List<InvalidField> fields) {
		return new ApiResponse<>(false, null, new ErrorBody(errorCode.code(), errorCode.message(), fields));
	}

	public record ErrorBody(String code, String message, List<InvalidField> fields) {
	}

	public record InvalidField(String field, String reason) {
	}
}
