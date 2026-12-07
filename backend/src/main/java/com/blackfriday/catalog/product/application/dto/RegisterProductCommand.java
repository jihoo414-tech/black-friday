package com.blackfriday.catalog.product.application.dto;

import java.util.List;

/** 상품 등록에 필요한 값. 규칙 검사는 도메인이 한다. */
public record RegisterProductCommand(Long brandId, String name, long listPrice, List<Option> options) {

	public record Option(String color, String size) {
	}
}
