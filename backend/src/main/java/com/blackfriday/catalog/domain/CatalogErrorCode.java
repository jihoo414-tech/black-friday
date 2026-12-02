package com.blackfriday.catalog.domain;

import com.blackfriday.global.web.ErrorCode;
import org.springframework.http.HttpStatus;

public enum CatalogErrorCode implements ErrorCode {

	INVALID_BRAND_NAME(HttpStatus.BAD_REQUEST, "브랜드 이름은 1자 이상 100자 이하로 입력해 주세요."),
	DUPLICATE_BRAND_NAME(HttpStatus.CONFLICT, "이미 등록된 브랜드 이름입니다."),
	INVALID_PRODUCT_NAME(HttpStatus.BAD_REQUEST, "상품 이름은 1자 이상 200자 이하로 입력해 주세요."),
	INVALID_OPTION(HttpStatus.BAD_REQUEST, "옵션의 색상과 사이즈는 각각 1자 이상 50자 이하로 입력해 주세요."),
	OPTION_REQUIRED(HttpStatus.BAD_REQUEST, "옵션을 하나 이상 입력해 주세요."),
	DUPLICATE_OPTION(HttpStatus.BAD_REQUEST, "같은 색상과 사이즈의 옵션이 이미 있습니다.");

	private final HttpStatus status;
	private final String message;

	CatalogErrorCode(HttpStatus status, String message) {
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
