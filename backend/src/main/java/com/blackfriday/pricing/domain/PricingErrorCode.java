package com.blackfriday.pricing.domain;

import com.blackfriday.global.web.ErrorCode;
import org.springframework.http.HttpStatus;

public enum PricingErrorCode implements ErrorCode {

	INVALID_MONEY(HttpStatus.BAD_REQUEST, "금액은 1원 이상으로 입력해 주세요.");

	private final HttpStatus status;
	private final String message;

	PricingErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	@Override
	public HttpStatus status() {
		return status;
	}

	@Override
	public String code() {
		return "PRICING_" + name();
	}

	@Override
	public String message() {
		return message;
	}
}
