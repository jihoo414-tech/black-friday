package com.blackfriday.global.web;

/** 규칙 위반을 알리는 예외. GlobalExceptionHandler가 errorCode대로 응답한다. */
public class BusinessException extends RuntimeException {

	private final ErrorCode errorCode;

	public BusinessException(ErrorCode errorCode) {
		super(errorCode.message());
		this.errorCode = errorCode;
	}

	public ErrorCode errorCode() {
		return errorCode;
	}
}
