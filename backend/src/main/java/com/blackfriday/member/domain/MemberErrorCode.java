package com.blackfriday.member.domain;

import com.blackfriday.global.web.ErrorCode;
import org.springframework.http.HttpStatus;

public enum MemberErrorCode implements ErrorCode {

	DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 가입된 이메일입니다."),
	/** 이메일이 없는 경우와 비밀번호가 틀린 경우를 나누지 않는다. 나누면 가입 여부가 드러난다. */
	INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
	INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "다시 로그인해 주세요.");

	private final HttpStatus status;
	private final String message;

	MemberErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	@Override
	public HttpStatus status() {
		return status;
	}

	@Override
	public String code() {
		return "MEMBER_" + name();
	}

	@Override
	public String message() {
		return message;
	}
}
