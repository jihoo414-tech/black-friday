package com.blackfriday.catalog.brand.domain;

import com.blackfriday.global.web.ErrorCode;
import org.springframework.http.HttpStatus;

public enum BrandErrorCode implements ErrorCode {

	INVALID_BRAND_NAME(HttpStatus.BAD_REQUEST, "브랜드 이름은 1자 이상 100자 이하로 입력해 주세요."),
	DUPLICATE_BRAND_NAME(HttpStatus.CONFLICT, "이미 등록된 브랜드 이름입니다."),
	BRAND_NOT_FOUND(HttpStatus.NOT_FOUND, "브랜드를 찾을 수 없습니다.");

	private final HttpStatus status;
	private final String message;

	BrandErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	@Override
	public HttpStatus status() {
		return status;
	}

	@Override
	public String code() {
		return "CATALOG_" + name();
	}

	@Override
	public String message() {
		return message;
	}
}
