package com.blackfriday.catalog.product.domain;

import com.blackfriday.global.web.ErrorCode;
import org.springframework.http.HttpStatus;

public enum ProductErrorCode implements ErrorCode {

	INVALID_PRODUCT_NAME(HttpStatus.BAD_REQUEST, "상품 이름은 1자 이상 200자 이하로 입력해 주세요."),
	INVALID_OPTION(HttpStatus.BAD_REQUEST, "옵션의 색상과 사이즈는 각각 1자 이상 50자 이하로 입력해 주세요."),
	OPTION_REQUIRED(HttpStatus.BAD_REQUEST, "옵션을 하나 이상 입력해 주세요."),
	DUPLICATE_OPTION(HttpStatus.BAD_REQUEST, "같은 색상과 사이즈의 옵션이 이미 있습니다."),
	PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다.");

	private final HttpStatus status;
	private final String message;

	ProductErrorCode(HttpStatus status, String message) {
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
